const loginForm = document.getElementById("login-form");

loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    // Use Register's endpoint, or the form's default login endpoint
    const endpoint = e.submitter?.getAttribute("formaction") || loginForm.action;

    try {
        const response = await fetch(endpoint, {
            method: "POST",
            body: new URLSearchParams(new FormData(loginForm))
        });

        alert(await response.text());
    } catch {
        alert("Error submitting form.");
    }
});