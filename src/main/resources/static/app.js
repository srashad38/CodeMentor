const form = document.querySelector("#analysisForm");
const codeInput = document.querySelector("#code");
const languageInput = document.querySelector("#language");
const characterCount = document.querySelector("#characterCount");
const exampleButton = document.querySelector("#exampleButton");
const codeFile = document.querySelector("#codeFile");

const samples = [...(document.querySelector("#demoSamples")?.content.querySelectorAll("textarea") ?? [])];

function updateCount() {
    if (characterCount && codeInput) characterCount.textContent = codeInput.value.length;
}

codeInput?.addEventListener("input", updateCount);
updateCount();

codeInput?.addEventListener("keydown", event => {
    if (event.key === "Tab") {
        event.preventDefault();
        const start = codeInput.selectionStart;
        codeInput.setRangeText("    ", start, codeInput.selectionEnd, "end");
        updateCount();
    }
});

function loadSample(level) {
    const sample = samples.find(item => item.dataset.language === languageInput.value && item.dataset.level === level);
    if (!sample) return;
    codeInput.value = sample.value;
    updateCount();
    codeInput.focus();
}
exampleButton?.addEventListener("click", () => loadSample("Simple"));
document.querySelector("#complexExampleButton")?.addEventListener("click", () => loadSample("Complex"));

codeFile?.addEventListener("change", async () => {
    const file = codeFile.files?.[0];
    if (!file) return;
    const content = await file.text().catch(() => null);
    codeFile.value = "";
    if (content === null) {
        alert("This file could not be read. Try again or paste the code.");
        return;
    }
    if (content.length > 20_000) {
        alert("Please choose a code file with 20,000 characters or fewer.");
        return;
    }
    codeInput.value = content;
    const extension = file.name.split(".").pop().toLowerCase();
    const languages = { java: "Java", py: "Python", js: "JavaScript", ts: "TypeScript", cpp: "C++", cc: "C++", cs: "C#", go: "Go", rs: "Rust" };
    if (languages[extension]) languageInput.value = languages[extension];
    updateCount();
    codeInput.focus();
});

function setSubmitting(submitting) {
    const button = document.querySelector("#analyzeButton");
    if (!button) return;
    button.disabled = submitting;
    button.querySelector(".button-label").hidden = submitting;
    button.querySelector(".button-loading").hidden = !submitting;
}
form?.addEventListener("submit", () => setSubmitting(true));
window.addEventListener("pageshow", () => setSubmitting(false));

document.querySelectorAll("[data-copy-target]").forEach(button => {
    button.addEventListener("click", async () => {
        const target = document.getElementById(button.dataset.copyTarget);
        if (!target) return;
        try {
            await navigator.clipboard.writeText(target.textContent);
            button.textContent = "Copied";
        } catch {
            const range = document.createRange();
            range.selectNodeContents(target);
            const selection = window.getSelection();
            selection.removeAllRanges();
            selection.addRange(range);
            button.textContent = "Selected — copy manually";
        }
        setTimeout(() => button.textContent = "Copy", 1400);
    });
});

const hintItems = [...document.querySelectorAll(".staged-hints li")];
const revealHintButton = document.querySelector(".reveal-hint");
const hintsViewedInput = document.querySelector("#hintsViewed");
let hintsViewed = Math.min(1, hintItems.length);
const previousHintsViewed = Number(hintsViewedInput?.value) || 0;
while (hintsViewed < Math.min(previousHintsViewed, hintItems.length)) {
    hintItems[hintsViewed++].classList.remove("locked-hint");
}
if (revealHintButton && hintsViewed === hintItems.length) {
    revealHintButton.textContent = "All hints revealed";
    revealHintButton.disabled = true;
}

revealHintButton?.addEventListener("click", () => {
    const next = hintItems.find(item => item.classList.contains("locked-hint"));
    if (next) {
        next.classList.remove("locked-hint");
        hintsViewed += 1;
        if (hintsViewedInput) hintsViewedInput.value = hintsViewed;
    }
    if (!hintItems.some(item => item.classList.contains("locked-hint"))) {
        revealHintButton.textContent = "All hints revealed";
        revealHintButton.disabled = true;
    }
});

document.querySelector(".show-solution")?.addEventListener("click", () => {
    document.querySelector(".solution-panel")?.classList.remove("is-locked");
    document.querySelector("#correctedCode")?.focus({ preventScroll: true });
});

if (document.querySelector("#results")) {
    document.querySelector("#results").scrollIntoView({ behavior: "smooth", block: "start" });
}
