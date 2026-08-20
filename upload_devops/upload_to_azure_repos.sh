#!/usr/bin/env bash

set -euo pipefail

organization="LHG-Crew"
project="CRT_JCT"
repository="CRT_JCT_RuleConnect"
auth_user="$organization"
branch="main"
commit_message="Upload file"

usage() {
    printf 'Usage: %s [-b branch] [-m commit-message] FILE [REPOSITORY_PATH|REPOSITORY_URL]\n' "$0"
    printf '\nEnvironment: AZURE_DEVOPS_PAT must contain a PAT with Code Read & Write permission.\n'
}

while getopts ':b:m:h' option; do
    case "$option" in
        b) branch="$OPTARG" ;;
        m) commit_message="$OPTARG" ;;
        h)
            usage
            exit 0
            ;;
        :|\?)
            usage >&2
            exit 2
            ;;
    esac
done
shift $((OPTIND - 1))

if [[ $# -lt 1 || $# -gt 2 ]]; then
    usage >&2
    exit 2
fi

local_file=$1
repository_path=""
if [[ $# -eq 2 && ( "$2" == http://* || "$2" == https://* ) ]]; then
    repository_url=${2%/}
    if [[ "$repository_url" =~ ^https://([^@/]+@)?dev\.azure\.com/([^/]+)/([^/]+)/_git/([^/?]+)$ ]]; then
        auth_user=${BASH_REMATCH[1]%@}
        auth_user=${auth_user:-${BASH_REMATCH[2]}}
        organization=${BASH_REMATCH[2]}
        project=${BASH_REMATCH[3]}
        repository=${BASH_REMATCH[4]}
    else
        printf 'Error: invalid Azure Repos URL: %s\n' "$2" >&2
        exit 2
    fi
else
    repository_path=${2:-/$(basename "$local_file")}
fi
repository_path=${repository_path:-/$(basename "$local_file")}
repository_path=/${repository_path#/}

if [[ ! -f "$local_file" || ! -r "$local_file" ]]; then
    printf 'Error: file does not exist or is not readable: %s\n' "$local_file" >&2
    exit 1
fi

if [[ -z "${AZURE_DEVOPS_PAT:-}" ]]; then
    printf 'Error: AZURE_DEVOPS_PAT is not set.\n' >&2
    exit 1
fi

for command_name in curl python3 mktemp; do
    if ! command -v "$command_name" >/dev/null 2>&1; then
        printf 'Error: required command not found: %s\n' "$command_name" >&2
        exit 1
    fi
done

api_base="https://dev.azure.com/${organization}/${project}/_apis/git/repositories/${repository}"
ref_response=$(mktemp)
item_body=$(mktemp)
push_body=$(mktemp)
auth_file=$(mktemp)
chmod 600 "$auth_file"
printf 'machine dev.azure.com login %s password %s\n' "$auth_user" "$AZURE_DEVOPS_PAT" >"$auth_file"
cleanup() {
    rm -f "$ref_response" "$item_body" "$push_body" "$auth_file"
}
trap cleanup EXIT

if ! curl --fail --silent --show-error \
    --netrc-file "$auth_file" \
    "${api_base}/refs?filter=heads/${branch}&api-version=7.1" \
    --output "$ref_response"; then
    printf 'Error: could not read branch ref for %s.\n' "$branch" >&2
    exit 1
fi

old_object_id=$(python3 - "$ref_response" <<'PY'
import json
import sys

with open(sys.argv[1], encoding="utf-8") as response_file:
    response = json.load(response_file)

values = response.get("value", [])
if len(values) != 1 or not values[0].get("objectId"):
    raise SystemExit("branch not found or ambiguous")
print(values[0]["objectId"])
PY
) || {
    printf 'Error: branch not found: %s\n' "$branch" >&2
    exit 1
}

encoded_path=$(python3 - "$repository_path" <<'PY'
from urllib.parse import quote
import sys

print(quote(sys.argv[1], safe="/"))
PY
)

item_status=$(curl --silent --show-error --output "$item_body" --write-out '%{http_code}' \
    --netrc-file "$auth_file" \
    "${api_base}/items?path=${encoded_path}&versionDescriptor.version=${branch}&versionDescriptor.versionType=branch&api-version=7.1")
case "$item_status" in
    200) change_type="edit" ;;
    404) change_type="add" ;;
    *)
        printf 'Error: could not determine whether repository path exists (HTTP %s).\n' "$item_status" >&2
        cat "$item_body" >&2
        exit 1
        ;;
esac

python3 - "$local_file" "$repository_path" "$branch" "$old_object_id" "$change_type" "$commit_message" "$push_body" <<'PY'
import base64
import json
import sys

local_file, repository_path, branch, old_object_id, change_type, message, output_file = sys.argv[1:]
with open(local_file, "rb") as source_file:
    content = base64.b64encode(source_file.read()).decode("ascii")

payload = {
    "refUpdates": [{
        "name": f"refs/heads/{branch}",
        "oldObjectId": old_object_id,
    }],
    "commits": [{
        "comment": message,
        "changes": [{
            "changeType": change_type,
            "item": {"path": repository_path},
            "newContent": {
                "content": content,
                "contentType": "base64encoded",
            },
        }],
    }],
}

with open(output_file, "w", encoding="utf-8") as target_file:
    json.dump(payload, target_file)
PY

curl --fail --silent --show-error \
    --netrc-file "$auth_file" \
    --header 'Content-Type: application/json' \
    --data-binary "@${push_body}" \
    "${api_base}/pushes?api-version=7.1" >/dev/null

printf 'Uploaded %s to %s on branch %s.\n' "$local_file" "$repository_path" "$branch"
