const CONFIG_URL =
    "/usermaintenance/api/config";

let configuration = null;
let selectedOption = null;

async function loadConfig() {

    try {

        const response =
            await fetch(CONFIG_URL);

        if (!response.ok) {
            throw new Error(
                `HTTP Error: ${response.status}`);
        }

        configuration =
            await response.json();

        if (!validateConfiguration(configuration)) {
            throw new Error(
                "Invalid configuration format");
        }

        renderMenu();

    } catch (error) {

        updateStatus(
            "Unable to load configuration: " + error.message,
            "error"
        );

        console.error(error);
    }
}

function validateConfiguration(config) {
    if (!config || !Array.isArray(config.options)) {
        return false;
    }
    return config.options.every(opt =>
        opt.id !== undefined &&
        opt.name &&
        opt.description !== undefined
    );
}

window.addEventListener(
    "unhandledrejection",
    event => {
        console.error(
            "Unhandled promise rejection:",
            event.reason);
        updateStatus(
            "An unexpected error occurred",
            "error");
    }
);

function renderMenu() {

    if (!configuration || !configuration.options) {
        updateStatus(
            "Configuration is missing",
            "error"
        );
        return;
    }

    const container =
        document.getElementById(
            "menu-container"
        );

    if (!container) {
        console.error(
            "menu-container element not found");
        return;
    }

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

                const nameDiv =
                    document.createElement(
                        "div");
                nameDiv.className =
                    "option-name";

                if (index === 0) {
                    nameDiv.textContent =
                        option.name;
                } else {
                    const radio =
                        document.createElement(
                            "input");
                    radio.type = "radio";
                    radio.name = "menu";
                    radio.value = index;
                    nameDiv.appendChild(radio);

                    const text =
                        document.createTextNode(
                            `${displayId}: ${option.name}`);
                    nameDiv.appendChild(text);
                }

                div.appendChild(nameDiv);

                const descDiv =
                    document.createElement(
                        "div");
                descDiv.className =
                    "option-description";
                descDiv.textContent =
                    option.description;
                div.appendChild(descDiv);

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

    if (!selectedOption || !selectedOption.script) {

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
                            "application/json",
                        "X-Requested-With":
                            "XMLHttpRequest"
                    },
                    body: JSON.stringify({
                        script:
                            selectedOption.script
                    })
                }
            );

        if (!response.ok) {
            throw new Error(
                `HTTP Error: ${response.status}`);
        }

        const result =
            await response.json();

        if (result && result.success === true) {

            updateStatus(
                result.message || "Script executed successfully",
                "success"
            );

        } else {

            updateStatus(
                result?.message || "Script execution failed",
                "error"
            );
        }

    } catch (error) {

        updateStatus(
            "Error: " + error.message,
            "error"
        );

        console.error(error);
    }
}

loadConfig();