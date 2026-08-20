# Azure Repos File Upload

`upload_to_azure_repos.sh` kopiert eine lokale Datei ohne Git-Client in das Azure-Repository `CRT_JCT_RuleConnect`. Es verwendet die Azure-DevOps-Git-REST-API und erstellt dabei einen normalen Commit.

## Voraussetzungen auf RHEL 8.10

```text
curl
python3
```

Beide Programme sind in der Regel in den RHEL-8-Repositories enthalten. Das Script benoetigt keinen Git-Client.

## Authentifizierung

Erstelle in Azure DevOps einen Personal Access Token (PAT) mit mindestens `Code: Read & Write` und setze ihn nur fuer die aktuelle Shell:

```bash
export AZURE_DEVOPS_PAT='PAT_HIER_SETZEN'
```

Der PAT wird nicht als Kommandozeilenparameter uebergeben. Er sollte nicht in Dateien oder in Shell-History gespeichert werden.

## Verwendung

Script ausfuehrbar machen:

```bash
chmod 750 upload_to_azure_repos.sh
```

Datei mit gleichem Namen in die Root des Repositories laden:

```bash
./upload_to_azure_repos.sh /opt/dateien/rule.xml
```

Zielpfad, Branch und Commit-Nachricht angeben:

```bash
./upload_to_azure_repos.sh \
	-b main \
	-m 'Upload rule.xml' \
	/opt/dateien/rule.xml \
	/rules/rule.xml
```

Alternativ kann als zweites Argument die URL jedes Azure-Repositories angegeben
werden. Organisation, Projekt und Repository werden daraus ermittelt; die Datei
wird unter ihrem lokalen Dateinamen im Repository-Root abgelegt:

```bash
./upload_to_azure_repos.sh \
	-b main \
	-m '1st commit message' \
	./testfile \
	https://LHG-Crew@dev.azure.com/LHG-Crew/CRT_JCT/_git/CRT_JCT_RuleConnect
```

Der Branch muss bereits existieren. Bei konkurrierenden Aenderungen bricht Azure DevOps den Push ab, wenn sich der Branch seit dem Lesen des Branch-Stands geaendert hat. Das Script kodiert den Dateiinhalt als Base64 und kann daher auch Binaerdateien uebertragen.
