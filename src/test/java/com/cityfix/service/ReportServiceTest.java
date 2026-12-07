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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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
        when(upvoteRepository.existsByReportIdAndVoterEmail(1L, "ben@example.com")).thenReturn(false);
        when(reportRepository.save(report)).thenReturn(report);

        Report result = reportService.upvoteReport(1L, "ben@example.com");

        assertThat(result.getUpvoteCount()).isEqualTo(3);
        verify(upvoteRepository).save(any(Upvote.class));
    }

    @Test
    void upvoteReportThrowsWhenEmailAlreadyVoted() {
        Report report = new Report();
        report.setId(1L);
        report.setUpvoteCount(2);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(upvoteRepository.existsByReportIdAndVoterEmail(1L, "ben@example.com")).thenReturn(true);

        assertThatThrownBy(() -> reportService.upvoteReport(1L, "ben@example.com"))
                .isInstanceOf(DuplicateUpvoteException.class);

        assertThat(report.getUpvoteCount()).isEqualTo(2);
        verify(upvoteRepository, never()).save(any(Upvote.class));
    }

    @Test
    void findReportsCapsPageSizeAndNormalizesArea() {
        Report report = new Report();
        report.setId(1L);
        report.setTitle("Pothole");
        Page<Report> pageResult = new PageImpl<>(List.of(report));
        when(reportRepository.findByFilters(eq("downtown"), eq(ReportStatus.REPORTED), eq(Category.POTHOLE), any(Pageable.class)))
                .thenReturn(pageResult);

        Page<Report> result = reportService.findReports("  Downtown ", ReportStatus.REPORTED, Category.POTHOLE,
                "votes", 1, 200);

        assertThat(result.getContent()).containsExactly(report);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(reportRepository).findByFilters(eq("downtown"), eq(ReportStatus.REPORTED), eq(Category.POTHOLE),
                pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(ReportService.MAX_PAGE_SIZE);
        assertThat(pageable.getSort().getOrderFor("upvoteCount")).extracting(Sort.Order::getDirection)
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void findReportsTreatsBlankAreaAsUnfiltered() {
        when(reportRepository.findByFilters(isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(Page.empty());

        reportService.findReports("   ", null, null, "newest", 0, 6);

        verify(reportRepository).findByFilters(isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void findReportsRejectsNegativePageOrNonPositiveSize() {
        assertThatThrownBy(() -> reportService.findReports(null, null, null, "newest", -1, 6))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("page must not be negative");

        assertThatThrownBy(() -> reportService.findReports(null, null, null, "newest", 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("size must be at least 1");
    }
}
