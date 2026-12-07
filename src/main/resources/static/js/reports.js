const filterForm = document.getElementById("filter-form");
const statsText = document.getElementById("stats");
const message = document.getElementById("message");
const reportList = document.getElementById("report-list");
const loadMoreButton = document.getElementById("load-more");

let currentPage = 0;
let currentFilters = {};
let latestRequestId = 0;
let isLoadingMore = false;

function createReportItem(report) {
    const status = document.createElement("span");
    status.className = badgeClass(report.status);
    status.textContent = formatLabel(report.status);

    const category = document.createElement("span");
    category.className = "tag";
    category.textContent = formatLabel(report.category);

    const badges = document.createElement("div");
    badges.className = "card-badges";
    badges.append(status, category);

    const link = document.createElement("a");
    link.href = "report.html?id=" + report.id;
    link.textContent = report.title;

    const title = document.createElement("h2");
    title.className = "card-title";
    title.append(link);

    const place = document.createElement("p");
    place.className = "card-place";
    place.textContent = report.address ? report.area + " - " + report.address : report.area;

    const votes = document.createElement("p");
    votes.className = "votes";
    votes.textContent = formatVotes(report.upvoteCount);

    const item = document.createElement("li");
    item.className = "card report-card";
    item.append(badges, title, place, votes);
    return item;
}

function showStats(stats) {
    const parts = Object.entries(stats.byStatus)
        .map(([status, count]) => formatLabel(status) + ": " + count);
    statsText.textContent = parts.join(" | ");
}

async function loadReports() {
    const requestId = ++latestRequestId;
    currentPage = 0;
    currentFilters = Object.fromEntries(new FormData(filterForm));
    isLoadingMore = false;
    loadMoreButton.hidden = true;
    loadMoreButton.disabled = false;
    loadMoreButton.textContent = "Load more";

    message.className = "message";
    message.textContent = "Loading reports...";
    reportList.replaceChildren();

    try {
        const [reportsPage, stats] = await Promise.all([
            getReports({ ...currentFilters, page: currentPage }),
            getStats()
        ]);
        if (requestId !== latestRequestId) {
            return;
        }
        showStats(stats);
        const reports = reportsPage.content || [];
        message.textContent = reports.length === 0 ? "No reports found. Try changing the filters." : "";
        reports.forEach(report => reportList.append(createReportItem(report)));
        loadMoreButton.hidden = !reportsPage.hasNext;
    } catch (error) {
        if (requestId !== latestRequestId) {
            return;
        }
        message.className = "message message-error";
        message.textContent = "Could not load reports: " + error.message;
    }
}

async function loadMoreReports() {
    if (isLoadingMore) {
        return;
    }
    const requestId = latestRequestId;
    const nextPage = currentPage + 1;
    isLoadingMore = true;
    loadMoreButton.disabled = true;
    loadMoreButton.textContent = "Loading...";
    message.className = "message";
    message.textContent = "";

    try {
        const reportsPage = await getReports({ ...currentFilters, page: nextPage });
        if (requestId !== latestRequestId) {
            return;
        }
        currentPage = nextPage;
        const reports = reportsPage.content || [];
        reports.forEach(report => reportList.append(createReportItem(report)));
        loadMoreButton.hidden = !reportsPage.hasNext;
    } catch (error) {
        if (requestId !== latestRequestId) {
            return;
        }
        message.className = "message message-error";
        message.textContent = "Could not load more reports: " + error.message;
    } finally {
        if (requestId === latestRequestId) {
            isLoadingMore = false;
            loadMoreButton.disabled = false;
            loadMoreButton.textContent = "Load more";
        }
    }
}

filterForm.addEventListener("submit", event => {
    event.preventDefault();
    loadReports();
});

loadMoreButton.addEventListener("click", loadMoreReports);

loadReports();
