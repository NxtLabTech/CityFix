const reportForm = document.getElementById("report-form");
const submitButton = reportForm.querySelector('button[type="submit"]');
const message = document.getElementById("message");

reportForm.addEventListener("submit", async event => {
    event.preventDefault();
    submitButton.disabled = true;
    message.className = "message";
    message.textContent = "Sending...";

    const report = {};
    for (const [key, value] of new FormData(reportForm)) {
        report[key] = typeof value === "string" ? value.trim() : value;
    }
    report.category = report.category || null;
    report.address = report.address || null;

    try {
        const createdReport = await createReport(report);
        window.location.href = "report.html?id=" + createdReport.id;
    } catch (error) {
        message.className = "message message-error";
        message.textContent = error.message;
        submitButton.disabled = false;
    }
});
