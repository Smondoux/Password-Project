// Not to be confused with passwordLength. Intuitive, I know
const outputLength = document.getElementById("generate-length");
const outputElement = document.getElementById("generate-output");

const passphraseOptionDiv = document.getElementById("passphrase-options");
const passphraseOption = document.getElementById("option-passphrase");
const wordcountOption = document.getElementById("option-wordcount");
const concatenatorOption = document.getElementById("option-concatenator");

const passwordOptionDiv = document.getElementById("password-options");
const passwordOption = document.getElementById("option-password");
const passwordLengthSlider = document.getElementById("option-passwordlength");
const passwordLengthLabel = document.getElementById("passwordlength-label");
passwordLengthLabel.textContent = passwordLengthSlider.value;

const generateButton = document.getElementById("generate-button");

// Check passwordOption by default and hide passphraseOptionDiv
passwordOption.checked = true;
passphraseOptionDiv.hidden = true;

// Update length label in real time
passwordLengthSlider.addEventListener("input", (e) => {
    passwordLengthLabel.textContent = e.target.value;
});

// Generate password if enabled and user modifies option 
passwordLengthSlider.addEventListener("change", (e) => {
    if (!passwordOption.checked) {
        return;
    }

    generateOutput();
});

// Generate passphrase if enabled and user modifies any option
wordcountOption.addEventListener("change", (e) => {
    if (!passphraseOption.checked) {
        return;
    }

    generateOutput();
});
concatenatorOption.addEventListener("change", (e) => {
    if (!passphraseOption.checked) {
        return;
    }

    generateOutput();
});

// Hide copy button. We show it later when a password is first generated
const copyButton = document.getElementById("copy-output");
copyButton.style.visibility = "hidden";

function copyOutput() {
    navigator.clipboard.writeText(document.getElementById("generate-output").textContent);
}

// Hide passphrase options for password, and vice versa
passwordOption.addEventListener("change", (e) => {
    if (e.target.checked) {
        passphraseOption.checked = false;
        passwordOptionDiv.hidden = false;
        passphraseOptionDiv.hidden = true;

        generateOutput();
    }
});
passphraseOption.addEventListener("change", (e) => {
    if (e.target.checked) {
        passwordOption.checked = false;
        passwordOptionDiv.hidden = true;
        passphraseOptionDiv.hidden = false;

        generateOutput();
    }
});

async function generateOutput() {
    try {
        let response;
        if (passwordOption.checked) {
            // Encodes special characters and passes arguments to the endpoint
            const params = new URLSearchParams({
                passwordLength: passwordLengthSlider.value,
            });
            response = await fetch(`/password?${params}`);
        } else if (passphraseOption.checked) {
            // Encodes special characters and passes arguments to the endpoint
            const params = new URLSearchParams({
                wordCount: wordcountOption.value,
                concatenator: concatenatorOption.value
            });
            response = await fetch(`/passphrase?${params}`)
        }

        if (!response.ok) throw new Error("Response not OK.");

        const generation = await response.text();
        formatOutput(generation); // Colors!!!
    } catch (error) {
        // Show error and print to console
        outputElement.style.fontSize = "1rem";
        outputElement.style.color = "red";
        outputElement.textContent = error;
        copyButton.style.visibility = "hidden";

        console.log(error);
    }
}

// Color output and set outputElement to this value
function formatOutput(output) {
    outputElement.textContent = "";
    outputElement.style.fontSize = "";
    outputElement.style.color = "black";
    copyButton.style.visibility = "visible";

    // Append each character of the generated password to a span so we can style each one
    for (const character of output) {
        const span = document.createElement("span");
        span.textContent = character;

        const numbersRegex = /[0-9]/;
        const symbolsRegex = /[^a-zA-Z0-9]/; // Technically this is a "not numbers or english letters" regex
        if (numbersRegex.test(character)) {
            span.style.color = "blue";
        } else if (symbolsRegex.test(character)) {
            span.style.color = "red";
        }

        outputElement.appendChild(span);
    }

    let passwordLength = outputElement.children.length;
    outputLength.textContent = `Length: ${passwordLength} characters`;
}

// Generate a password automatically on startup
generateOutput();