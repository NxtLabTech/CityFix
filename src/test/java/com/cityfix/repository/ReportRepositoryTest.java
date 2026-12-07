package com.cityfix.repository;

import com.cityfix.model.Category;
import com.cityfix.model.Report;
import com.cityfix.model.ReportStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ReportRepositoryTest {

    @Autowired
    private ReportRepository reportRepository;

    @Test
    void saveAndFindReport() {
        Report report = buildReport("Broken streetlight", Category.STREETLIGHT, "Riverside", ReportStatus.REPORTED, 0, LocalDateTime.now());

        Report savedReport = reportRepository.save(report);

        Report foundReport = reportRepository.findById(savedReport.getId()).orElseThrow();
        assertThat(foundReport.getTitle()).isEqualTo("Broken streetlight");
        assertThat(foundReport.getCategory()).isEqualTo(Category.STREETLIGHT);
        assertThat(foundReport.getUpvoteCount()).isZero();
    }

    @Test
    void findByFiltersSupportsPaginationAndFilters() {
        LocalDateTime base = LocalDateTime.of(2026, 1, 1, 10, 0);
        reportRepository.save(buildReport("Pothole 1", Category.POTHOLE, "Downtown", ReportStatus.REPORTED, 2, base));
        reportRepository.save(buildReport("Pothole 2", Category.POTHOLE, "Downtown", ReportStatus.REPORTED, 8, base.plusHours(1)));
        reportRepository.save(buildReport("Pothole 3", Category.POTHOLE, "Downtown", ReportStatus.REPORTED, 5, base.plusHours(2)));
        reportRepository.save(buildReport("Other area", Category.POTHOLE, "Riverside", ReportStatus.REPORTED, 20, base.plusHours(3)));
        reportRepository.save(buildReport("Fixed pothole", Category.POTHOLE, "Downtown", ReportStatus.FIXED, 15, base.plusHours(4)));

        Sort byVotes = Sort.by(Sort.Direction.DESC, "upvoteCount").and(Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Report> firstPage = reportRepository.findByFilters(
                "downtown", ReportStatus.REPORTED, Category.POTHOLE, PageRequest.of(0, 2, byVotes));
        Page<Report> secondPage = reportRepository.findByFilters(
                "downtown", ReportStatus.REPORTED, Category.POTHOLE, PageRequest.of(1, 2, byVotes));

        assertThat(firstPage.getTotalElements()).isEqualTo(3);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.hasNext()).isTrue();
        assertThat(firstPage.getContent()).extracting(Report::getTitle).containsExactly("Pothole 2", "Pothole 3");

        assertThat(secondPage.hasNext()).isFalse();
        assertThat(secondPage.getContent()).extracting(Report::getTitle).containsExactly("Pothole 1");
    }

    private Report buildReport(String title, Category category, String area, ReportStatus status,
                               int upvotes, LocalDateTime createdAt) {
        Report report = new Report();
        report.setTitle(title);
        report.setDescription("Sample description for " + title);
        report.setCategory(category);
        report.setArea(area);
        report.setAddress("Main St");
        report.setStatus(status);
        report.setReporterName("Ana");
        report.setReporterEmail("ana@example.com");
        report.setUpvoteCount(upvotes);
        report.setCreatedAt(createdAt);
        report.setUpdatedAt(createdAt);
        return report;
    }
}
