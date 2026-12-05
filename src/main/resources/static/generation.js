const outputLength = document.getElementById("generation-length");
const outputElement = document.getElementById("generate-output");

const passphraseOptionDiv = document.getElementById("passphrase-options");
const passphraseOption = document.getElementById("option-passphrase");
const wordcountOption = document.getElementById("option-wordcount");
const concatenatorOption = document.getElementById("option-concatenator");

const passwordOptionDiv = document.getElementById("password-options");
const passwordOption = document.getElementById("option-password");
const passwordLengthSlider = document.getElementById("option-passwordlength");
const passwordLengthLabel = document.getElementById("passwordlength-label");

const minNumbersOption = document.getElementById("option-minnumbers");
const minSpecialOption = document.getElementById("option-minspecial");

const generateButton = document.getElementById("generate-button");

const entropyElement = document.getElementById("generation-entropy");
const strengthMeter = document.getElementById("generation-strength");
const strengthNoteElement = document.getElementById("generation-strength-note");

// Check passwordOption by default and hide passphraseOptionDiv
passwordOption.checked = true;
passphraseOption.checked = false;
passphraseOptionDiv.hidden = true;

// Update labels with every input event, even before submission
// This gives us real-time feedback
passwordLengthSlider.addEventListener("input", () => {
    if (passwordLengthSlider.validity.valid) { passwordLengthLabel.value = passwordLengthSlider.value; }
    
});
passwordLengthLabel.addEventListener("input", () => {
    if (passwordLengthLabel.validity.valid) { passwordLengthSlider.value = passwordLengthLabel.value; }
});

// Generate passWORD if any options are updated.
// 
passwordLengthLabel.addEventListener("change", () => {
    if (passwordOption.checked) { generateOutput(); }
})

passwordLengthSlider.addEventListener("change", () => {
    if (passwordOption.checked) { generateOutput(); }
});

minNumbersOption.addEventListener("change", () => {
    if (passwordOption.checked) { generateOutput(); }
});

minSpecialOption.addEventListener("change", () => {
    if (passwordOption.checked) { generateOutput(); }
});

// Generate passPHRASE if any options are updated.
// 
wordcountOption.addEventListener("change", () => {
    if (passphraseOption.checked) { generateOutput(); }
});
concatenatorOption.addEventListener("change", () => {
    if (passphraseOption.checked) { generateOutput(); }
});

// Hide copy button. We show it after first generation
const copyButton = document.getElementById("copy-output");
copyButton.style.visibility = "hidden";

// Capture CTRL + C and send to clipboard
window.addEventListener("copy", () => {
    if (copyButton.style.visibility === "visible") { copyOutput(); }
});

// Pop-up notification on copy
let copyToastTimer;
const toast = document.getElementById("copy-toast");
toast.style.visibility = "hidden";
async function copyOutput() {
    toast.style.visibility = "visible";

    try {
        await navigator.clipboard.writeText(outputElement.textContent);
        toast.textContent = "Copied!";
    } catch {
        toast.textContent = "ERROR: Copy failed.";
    }

    // Cancel previous timeouts, if they exist
    clearTimeout(copyToastTimer);

    // Clear pop-up in 2 seconds
    copyToastTimer = setTimeout(() => { toast.style.visibility="hidden"; }, 1500);
}

// Hide passphrase options for password, and vice versa
passwordOption.addEventListener("change", () => {
    if (passwordOption.checked) {
        passphraseOption.checked = false;
        passwordOptionDiv.hidden = false;
        passphraseOptionDiv.hidden = true;

        generateOutput();
    } else {
        passwordOption.checked = true;
    }
});
passphraseOption.addEventListener("change", () => {
    if (passphraseOption.checked) {
        passwordOption.checked = false;
        passwordOptionDiv.hidden = true;
        passphraseOptionDiv.hidden = false;

        generateOutput();
    } else {
        passphraseOption.checked = true;
    }
});

let isGenerating = false;
async function generateOutput() {
    if (isGenerating) { return; }
    isGenerating = true;
    generateButton.disabled = true;

    try {
        const wordCount = wordcountOption.value || 5;
        const concatenator = concatenatorOption.value || '-';
        let response;
        let passwordCharacterSetSize;

        let generationType = "password";
        if (passwordOption.checked) {
            // Checks the input against the element's config. I wish I knew about this earlier...
            if (!passwordLengthLabel.reportValidity()) { return; }
            passwordLengthSlider.value = passwordLengthLabel.value;

            // Encodes special characters and passes arguments to the endpoint
            const params = new URLSearchParams({
                passwordLength: passwordLengthSlider.value,
                minNumbers: minNumbersOption.checked ? 1 : 0,
                minSpecial: minSpecialOption.checked ? 1 : 0
            });

            passwordCharacterSetSize = 52;
            if (minNumbersOption.checked) { passwordCharacterSetSize += 10 }
            if (minSpecialOption.checked) { passwordCharacterSetSize += 8 }

            response = await fetch(`/password?${params}`);
        } else if (passphraseOption.checked) {
            if (!wordcountOption.reportValidity()) { return; }
            if (!concatenatorOption.reportValidity()) { return; }

            // Encodes special characters and passes arguments to the endpoint
            const params = new URLSearchParams({
                wordCount: wordCount,
                concatenator: concatenator
            });
            response = await fetch(`/passphrase?${params}`)
            generationType = "passphrase";
        } else {
            // Fallback if neither are checked
            passwordOption.checked = true;
            passphraseOption.checked = false;
            
            throw new Error("Invalid selection.");
        }

        const generation = await response.text();
        if (!response.ok) throw new Error(generation);
    
        formatOutput(generation, generationType, wordCount, passwordCharacterSetSize); // Colors!!!
    } catch (error) {
        // Show error in output area and print to console
        outputElement.style.fontSize = "1rem";
        outputElement.style.color = "red";
        outputElement.textContent = error;
        copyButton.style.visibility = "hidden";

        console.log(error);
    } finally {
        isGenerating = false;
        generateButton.disabled = false;
    }
}

// Color output and set outputElement to this value
function formatOutput(output, type, wordCount, passwordCharacterSetSize) {
    // Check if our type is valid. Fallback to password if not
    if (!["password", "passphrase"].includes(type)) {
        throw new Error("Invalid generation type.");
    }

    // Reset the current output state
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
            span.style.color = "#0000ff";
        } else if (symbolsRegex.test(character)) {
            span.style.color = "#ff0000";
        } else {
            span.style.color = "black";
        }

        outputElement.appendChild(span);
    }

    outputLength.textContent = `Length: ${output.length} characters`;
    
    // Approx. entropy = char count * log2(length of char set)
    // For passphrases, one "char" is one word; 6^5 possible words = 7776 (set length)
    let passwordEntropy = 0;
    if (type === "password") {
        passwordEntropy = output.length * Math.log2(passwordCharacterSetSize);
    } else {
        passwordEntropy = wordCount * Math.log2(7776);
    }
    // Round to nearest integer
    passwordEntropy = Math.round(passwordEntropy);

    let strengthNote;
    strengthNoteElement.style.fontWeight = "normal";
    if (passwordEntropy < 60) {
        strengthNote = "Very weak password";
        strengthNoteElement.style.color = "red";
    } else if (passwordEntropy < 80) {
        strengthNote = "Weak password";
        strengthNoteElement.style.color = "yellow";
    } else if (passwordEntropy < 100) {
        strengthNote = "Strong password";
        strengthNoteElement.style.color = "green";
        strengthNoteElement.style.fontWeight = "bold";
    } else {
        strengthNote = "Very strong password!"
        strengthNoteElement.style.color = "white";
        strengthNoteElement.style.fontWeight = "bold";
    }
    strengthNoteElement.textContent = `${strengthNote}`;

    entropyElement.textContent = `Approximate entropy: ${passwordEntropy} bits`;
    strengthMeter.value = Math.min(passwordEntropy, 100);
}

// Generate a password automatically on startup
generateOutput();
