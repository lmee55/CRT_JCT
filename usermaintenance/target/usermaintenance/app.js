const CONFIG_URL =
    "/usermaintenance/api/config";

let configuration = null;
let selectedOption = null;

async function loadConfig() {

    try {

        const response =
            await fetch(CONFIG_URL);

        configuration =
            await response.json();

        renderMenu();

    } catch (error) {

        updateStatus(
            "Unable to load configuration.",
            "error"
        );

        console.error(error);
    }
}

function renderMenu() {

    const container =
        document.getElementById(
            "menu-container"
        );

    container.innerHTML = "";

    configuration.options
        .sort(
            (a, b) =>
                Number(a.id) - Number(b.id)
        )
        .forEach(
            (option, index) => {

                const div =
                    document.createElement(
                        "div"
                    );

                div.className =
                    index === 0
                        ? "option selected"
                        : "option";

                const displayId =
                    String(option.id)
                        .padStart(2, "0");

                if (index === 0) {
                    div.innerHTML = `
                        <div class="option-name">
                            ${option.name}
                        </div>

                        <div class="option-description">
                            ${option.description}
                        </div>
                    `;
                } else {
                    div.innerHTML = `
                        <div class="option-name">
                            <input
                                type="radio"
                                name="menu"
                                value="${index}"
                            >
                            ${displayId}: ${option.name}
                        </div>

                        <div class="option-description">
                            ${option.description}
                        </div>
                    `;
                }

                div.addEventListener(
                    "click",
                    () => selectOption(index)
                );

                container.appendChild(div);
            }
        );

    selectOption(0);
}

function selectOption(index) {

    selectedOption =
        configuration.options[index];

    document
        .querySelectorAll(".option")
        .forEach(
            e => e.classList.remove(
                "selected"
            )
        );

    if (index > 0) {
        const radioButtons =
            document.querySelectorAll(
                'input[name="menu"]'
            );
        if (radioButtons.length > index - 1) {
            radioButtons[index - 1].checked = true;
        }
    }

    document
        .querySelectorAll(
            ".option"
        )[index]
        .classList.add(
            "selected"
        );

    document
        .getElementById(
            "currentDescription"
        ).textContent =
        selectedOption.description;

    document
        .getElementById(
            "currentDocumentation"
        ).textContent =
        selectedOption.documentation;

    const startButton =
        document.getElementById(
            "startBtn"
        );

    startButton.disabled =
        selectedOption.script === "" || !selectedOption.script;

    updateStatus(
        "Ready",
        "info"
    );
}

function updateStatus(
    text,
    type
) {

    const status =
        document.getElementById(
            "statusMessage"
        );

    status.textContent = text;

    status.className =
        "status-" + type;
}

document
    .getElementById(
        "startBtn"
    )
    .addEventListener(
        "click",
        executeScript
    );

async function executeScript() {

    if (!selectedOption.script) {

        updateStatus(
            "Please select a function.",
            "error"
        );

        return;
    }

    try {

        updateStatus(
            "Executing script ...",
            "info"
        );

        const response =
            await fetch(
                "/usermaintenance/api/execute",
                {
                    method: "POST",
                    headers: {
                        "Content-Type":
                            "application/json"
                    },
                    body: JSON.stringify({
                        script:
                            selectedOption.script
                    })
                }
            );

        const result =
            await response.json();

        if (result.success) {

            updateStatus(
                result.message,
                "success"
            );

        } else {

            updateStatus(
                result.message,
                "error"
            );
        }

    } catch (error) {

        updateStatus(
            error.message,
            "error"
        );
    }
}

loadConfig();