const reportId = new URLSearchParams(window.location.search).get("id");
const message = document.getElementById("message");
const reportDetails = document.getElementById("report");
const upvoteForm = document.getElementById("upvote-form");
const upvoteMessage = document.getElementById("upvote-message");
const fixedLabel = document.getElementById("fixed-label");
const fixedValue = document.getElementById("fixed");

function updateFixedRow(status, fixedAt) {
    if (status === "REJECTED") {
        fixedLabel.hidden = true;
        fixedValue.hidden = true;
        fixedValue.textContent = "";
        return;
    }

    fixedLabel.hidden = false;
    fixedValue.hidden = false;

    if (status !== "FIXED") {
        fixedValue.textContent = "Not fixed yet";
        return;
    }

    const hasValidDate = typeof fixedAt === "string"
        && fixedAt.trim() !== ""
        && !Number.isNaN(new Date(fixedAt).getTime());

    fixedValue.textContent = hasValidDate ? formatDate(fixedAt) : "Date not recorded";
}

function showReport(report) {
    document.getElementById("title").textContent = report.title;
    document.getElementById("status").textContent = formatLabel(report.status);
    document.getElementById("status").className = badgeClass(report.status);
    document.getElementById("votes").textContent = formatVotes(report.upvoteCount);
    document.getElementById("description").textContent = report.description;
    document.getElementById("category").textContent = formatLabel(report.category);
    document.getElementById("area").textContent = report.area;
    document.getElementById("address").textContent = report.address || "Not given";
    document.getElementById("reporter").textContent = report.reporterName;
    document.getElementById("created").textContent = formatDate(report.createdAt);
    updateFixedRow(report.status, report.fixedAt);
}

async function loadReport() {
    if (!reportId) {
        message.className = "message message-error";
        message.textContent = "No report selected.";
        return;
    }

    try {
        const report = await getReport(reportId);
        showReport(report);
        message.textContent = "";
        reportDetails.hidden = false;
        upvoteForm.hidden = false;
    } catch (error) {
        message.className = "message message-error";
        message.textContent = "Could not load the report: " + error.message;
    }
}

upvoteForm.addEventListener("submit", async event => {
    event.preventDefault();
    upvoteMessage.className = "message";
    upvoteMessage.textContent = "Sending...";

    try {
        const report = await upvoteReport(reportId, document.getElementById("voterEmail").value);
        showReport(report);
        upvoteForm.reset();
        upvoteMessage.className = "message message-success";
        upvoteMessage.textContent = "Thank you, your vote was added.";
    } catch (error) {
        upvoteMessage.className = "message message-error";
        upvoteMessage.textContent = error.message;
    }
});

loadReport();
