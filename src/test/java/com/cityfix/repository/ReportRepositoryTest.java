package com.cityfix.repository;

import com.cityfix.model.Category;
import com.cityfix.model.Report;
import com.cityfix.model.ReportStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ReportRepositoryTest {

    @Autowired
    private ReportRepository reportRepository;

    @Test
    void saveAndFindReport() {
        Report report = new Report();
        report.setTitle("Broken streetlight");
        report.setDescription("The light on Park Road is out");
        report.setCategory(Category.STREETLIGHT);
        report.setArea("Riverside");
        report.setAddress("Park Road");
        report.setStatus(ReportStatus.REPORTED);
        report.setReporterName("Ana");
        report.setReporterEmail("ana@example.com");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());

        Report savedReport = reportRepository.save(report);

        Report foundReport = reportRepository.findById(savedReport.getId()).orElseThrow();
        assertThat(foundReport.getTitle()).isEqualTo("Broken streetlight");
        assertThat(foundReport.getCategory()).isEqualTo(Category.STREETLIGHT);
        assertThat(foundReport.getUpvoteCount()).isZero();
    }

    @Test
    void countByStatusAndCategory() {
        reportRepository.save(createReport(Category.STREETLIGHT, ReportStatus.REPORTED));
        reportRepository.save(createReport(Category.STREETLIGHT, ReportStatus.IN_PROGRESS));
        reportRepository.save(createReport(Category.GARBAGE, ReportStatus.REPORTED));

        assertThat(reportRepository.countByStatus(ReportStatus.REPORTED)).isEqualTo(2);
        assertThat(reportRepository.countByStatus(ReportStatus.IN_PROGRESS)).isEqualTo(1);
        assertThat(reportRepository.countByCategory(Category.STREETLIGHT)).isEqualTo(2);
        assertThat(reportRepository.countByCategory(Category.GARBAGE)).isEqualTo(1);
        assertThat(reportRepository.countByCategory(Category.POTHOLE)).isZero();
    }

    private Report createReport(Category category, ReportStatus status) {
        Report report = new Report();
        report.setTitle("Test report");
        report.setDescription("A test report description");
        report.setCategory(category);
        report.setArea("Riverside");
        report.setAddress("Park Road");
        report.setStatus(status);
        report.setReporterName("Ana");
        report.setReporterEmail("ana@example.com");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        return report;
    }
}
