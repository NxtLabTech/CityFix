
const reportForm = document.getElementById("report-form");
const message = document.getElementById("message");

const description = document.getElementById("description");
const descriptionCounter = document.getElementById("description-counter");

// Update character counter while typing, pasting or deleting
description.addEventListener("input", () => {
    descriptionCounter.textContent = `${description.value.length} / 2000`;
});

// Handle report submission
reportForm.addEventListener("submit", async event => {
    event.preventDefault();
    message.className = "message";
    message.textContent = "Sending...";

    const report = Object.fromEntries(new FormData(reportForm));
    report.category = report.category || null;

    try {
        const createdReport = await createReport(report);
        window.location.href = "report.html?id=" + createdReport.id;
    } catch (error) {
        message.className = "message message-error";
        message.textContent = error.message;
    }
});

