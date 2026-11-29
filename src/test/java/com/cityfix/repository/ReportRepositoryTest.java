package com.cityfix.repository;

import com.cityfix.model.Category;
import com.cityfix.model.Report;
import com.cityfix.model.ReportStatus;
import com.cityfix.model.Upvote;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ReportRepositoryTest {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UpvoteRepository upvoteRepository;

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
    void existsByReportIdAndVoterEmailIgnoreCaseMatchesDifferentCase() {
        Report report = new Report();
        report.setTitle("Pothole");
        report.setDescription("Large pothole");
        report.setCategory(Category.POTHOLE);
        report.setArea("Downtown");
        report.setStatus(ReportStatus.REPORTED);
        report.setReporterName("Ana");
        report.setReporterEmail("ana@example.com");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        Report savedReport = reportRepository.save(report);

        Upvote upvote = new Upvote();
        upvote.setReport(savedReport);
        upvote.setVoterEmail("ben@example.com");
        upvote.setCreatedAt(LocalDateTime.now());
        upvoteRepository.save(upvote);

        assertThat(upvoteRepository.existsByReportIdAndVoterEmailIgnoreCase(savedReport.getId(), "BEN@EXAMPLE.COM"))
                .isTrue();
    }
}
