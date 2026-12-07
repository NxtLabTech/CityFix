const STATUSES = ["REPORTED", "IN_PROGRESS", "FIXED", "REJECTED"];

const message = document.getElementById("message");
const reportList = document.getElementById("report-list");

function createStatusSelect(report, badge) {
    const select = document.createElement("select");
    select.setAttribute("aria-label", "Status of " + report.title);

    for (const status of STATUSES) {
        const option = document.createElement("option");
        option.value = status;
        option.textContent = formatLabel(status);
        option.selected = status === report.status;
        select.append(option);
    }

    select.addEventListener("change", () => changeStatus(report, select, badge));
    return select;
}

function createCell(content, label) {
    const cell = document.createElement("td");
    const labelElement = document.createElement("span");
    labelElement.className = "mobile-cell-label";
    labelElement.textContent = label;
    cell.append(labelElement, content);
    return cell;
}

function createReportRow(report) {
    const link = document.createElement("a");
    link.href = "report.html?id=" + report.id;
    link.textContent = report.title;

    const badge = document.createElement("span");
    badge.className = badgeClass(report.status);
    badge.textContent = formatLabel(report.status);

    const row = document.createElement("tr");
    row.append(
        createCell(link, "Title"),
        createCell(report.area, "Area"),
        createCell(formatLabel(report.category), "Category"),
        createCell(badge, "Status"),
        createCell(formatVotes(report.upvoteCount), "Votes"),
        createCell(createStatusSelect(report, badge), "Change status")
    );
    return row;
}

async function changeStatus(report, select, badge) {
    const newStatus = select.value;
    message.className = "message";
    message.textContent = "Saving...";

    try {
        await updateStatus(report.id, newStatus);
        report.status = newStatus;
        badge.className = badgeClass(newStatus);
        badge.textContent = formatLabel(newStatus);
        message.className = "message message-success";
        message.textContent = "Status of \"" + report.title + "\" changed to " + formatLabel(newStatus) + ".";
    } catch (error) {
        message.className = "message message-error";
        message.textContent = "Could not change the status: " + error.message;
        select.value = report.status;
    }
}

async function loadReports() {
    message.textContent = "Loading reports...";
    try {
        const reports = await getReports({});
        reportList.replaceChildren(...reports.map(createReportRow));
        message.textContent = "";
    } catch (error) {
        message.className = "message message-error";
        message.textContent = "Could not load reports: " + error.message;
    }
}

loadReports();
