package com.cityfix.service;

import com.cityfix.dto.CreateReportRequest;
import com.cityfix.exception.DuplicateUpvoteException;
import com.cityfix.exception.ReportNotFoundException;
import com.cityfix.model.Category;
import com.cityfix.model.Report;
import com.cityfix.model.ReportStatus;
import com.cityfix.model.Upvote;
import com.cityfix.repository.ReportRepository;
import com.cityfix.repository.UpvoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private UpvoteRepository upvoteRepository;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(reportRepository, upvoteRepository);
    }

    @Test
    void createReportStartsAsReportedWithZeroVotes() {
        CreateReportRequest request = new CreateReportRequest("Pothole", "Deep hole in the road",
                Category.POTHOLE, "Downtown", "Main St near no. 42", "Ana", "ana@example.com");
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Report report = reportService.createReport(request);

        assertThat(report.getTitle()).isEqualTo("Pothole");
        assertThat(report.getStatus()).isEqualTo(ReportStatus.REPORTED);
        assertThat(report.getUpvoteCount()).isZero();
        assertThat(report.getCreatedAt()).isNotNull();
        assertThat(report.getUpdatedAt()).isNotNull();
    }

    @Test
    void createReportNormalizesEmailAndBlankAddress() {
        CreateReportRequest request = new CreateReportRequest("  Pothole  ", "  Deep hole  ",
                Category.POTHOLE, "  Downtown  ", "   ", "  Ana  ", "  Ana@Example.COM  ");
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Report report = reportService.createReport(request);

        assertThat(report.getTitle()).isEqualTo("Pothole");
        assertThat(report.getArea()).isEqualTo("Downtown");
        assertThat(report.getAddress()).isNull();
        assertThat(report.getReporterEmail()).isEqualTo("ana@example.com");
    }

    @Test
    void findReportByIdThrowsWhenReportDoesNotExist() {
        when(reportRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reportService.findReportById(99L))
                .isInstanceOf(ReportNotFoundException.class)
                .hasMessage("Report with id 99 not found");
    }

    @Test
    void upvoteReportIncreasesUpvoteCount() {
        Report report = new Report();
        report.setId(1L);
        report.setUpvoteCount(2);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(upvoteRepository.existsByReportIdAndVoterEmailIgnoreCase(1L, "ben@example.com")).thenReturn(false);
        when(reportRepository.save(report)).thenReturn(report);

        Report result = reportService.upvoteReport(1L, "  Ben@Example.com  ");

        assertThat(result.getUpvoteCount()).isEqualTo(3);
        ArgumentCaptor<Upvote> upvoteCaptor = ArgumentCaptor.forClass(Upvote.class);
        verify(upvoteRepository).saveAndFlush(upvoteCaptor.capture());
        assertThat(upvoteCaptor.getValue().getVoterEmail()).isEqualTo("ben@example.com");
    }

    @Test
    void upvoteReportThrowsWhenEmailAlreadyVoted() {
        Report report = new Report();
        report.setId(1L);
        report.setUpvoteCount(2);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(upvoteRepository.existsByReportIdAndVoterEmailIgnoreCase(1L, "ben@example.com")).thenReturn(true);

        assertThatThrownBy(() -> reportService.upvoteReport(1L, "Ben@Example.com"))
                .isInstanceOf(DuplicateUpvoteException.class);

        assertThat(report.getUpvoteCount()).isEqualTo(2);
        verify(upvoteRepository, never()).saveAndFlush(any(Upvote.class));
    }

    @Test
    void upvoteReportThrowsDuplicateOnConcurrentConstraintViolation() {
        Report report = new Report();
        report.setId(1L);
        report.setUpvoteCount(2);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(upvoteRepository.existsByReportIdAndVoterEmailIgnoreCase(1L, "ben@example.com")).thenReturn(false);
        when(upvoteRepository.saveAndFlush(any(Upvote.class))).thenThrow(new DataIntegrityViolationException("unique"));

        assertThatThrownBy(() -> reportService.upvoteReport(1L, "ben@example.com"))
                .isInstanceOf(DuplicateUpvoteException.class);

        assertThat(report.getUpvoteCount()).isEqualTo(2);
    }

    @Test
    void updateStatusSetsFixedAtAndClearsWhenReopened() {
        Report report = new Report();
        report.setId(1L);
        report.setStatus(ReportStatus.REPORTED);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(reportRepository.save(report)).thenReturn(report);

        reportService.updateStatus(1L, ReportStatus.FIXED);
        LocalDateTime fixedAt = report.getFixedAt();
        assertThat(fixedAt).isNotNull();

        reportService.updateStatus(1L, ReportStatus.IN_PROGRESS);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.IN_PROGRESS);
        assertThat(report.getFixedAt()).isNull();
    }

    @Test
    void findReportsIgnoresBlankAreaAndMatchesTrimmedArea() {
        Report downtown = new Report();
        downtown.setArea("Downtown");
        Report riverside = new Report();
        riverside.setArea("Riverside");
        when(reportRepository.findAll(any(Sort.class))).thenReturn(List.of(downtown, riverside));

        assertThat(reportService.findReports("   ", null, null, "newest")).hasSize(2);
        assertThat(reportService.findReports("  downtown ", null, null, "votes")).containsExactly(downtown);
    }
}
