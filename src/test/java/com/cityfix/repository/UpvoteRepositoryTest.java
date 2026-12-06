package com.cityfix.repository;

import com.cityfix.model.Category;
import com.cityfix.model.Report;
import com.cityfix.model.ReportStatus;
import com.cityfix.model.Upvote;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class UpvoteRepositoryTest {

    @Autowired
    private UpvoteRepository upvoteRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Test
    void existsByReportIdAndVoterEmailMatchesOnlyTheReportAndEmailPair() {
        Report firstReport = reportRepository.save(createReport());
        Report secondReport = reportRepository.save(createReport());
        upvoteRepository.save(createUpvote(firstReport, "voter@example.com"));

        assertThat(upvoteRepository.existsByReportIdAndVoterEmail(firstReport.getId(), "voter@example.com")).isTrue();
        assertThat(upvoteRepository.existsByReportIdAndVoterEmail(firstReport.getId(), "other@example.com")).isFalse();
        assertThat(upvoteRepository.existsByReportIdAndVoterEmail(secondReport.getId(), "voter@example.com")).isFalse();
        assertThat(upvoteRepository.existsByReportIdAndVoterEmail(999L, "voter@example.com")).isFalse();
    }

    @Test
    void rejectsDuplicateUpvoteForSameReportAndEmail() {
        Report report = reportRepository.save(createReport());
        upvoteRepository.saveAndFlush(createUpvote(report, "voter@example.com"));

        assertThatThrownBy(() -> upvoteRepository.saveAndFlush(createUpvote(report, "voter@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Report createReport() {
        Report report = new Report();
        report.setTitle("Test report");
        report.setDescription("A test report description");
        report.setCategory(Category.STREETLIGHT);
        report.setArea("Riverside");
        report.setAddress("Park Road");
        report.setStatus(ReportStatus.REPORTED);
        report.setReporterName("Ana");
        report.setReporterEmail("ana@example.com");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        return report;
    }

    private Upvote createUpvote(Report report, String voterEmail) {
        Upvote upvote = new Upvote();
        upvote.setReport(report);
        upvote.setVoterEmail(voterEmail);
        upvote.setCreatedAt(LocalDateTime.now());
        return upvote;
    }
}
