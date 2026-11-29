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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final ReportRepository reportRepository;
    private final UpvoteRepository upvoteRepository;

    public ReportService(ReportRepository reportRepository, UpvoteRepository upvoteRepository) {
        this.reportRepository = reportRepository;
        this.upvoteRepository = upvoteRepository;
    }

    public Report createReport(CreateReportRequest request) {
        LocalDateTime now = LocalDateTime.now();

        Report report = new Report();
        report.setTitle(request.title());
        report.setDescription(request.description());
        report.setCategory(request.category());
        report.setArea(request.area());
        report.setAddress(request.address());
        report.setReporterName(request.reporterName());
        report.setReporterEmail(normalizeEmail(request.reporterEmail()));
        report.setStatus(ReportStatus.REPORTED);
        report.setUpvoteCount(0);
        report.setCreatedAt(now);
        report.setUpdatedAt(now);

        Report savedReport = reportRepository.save(report);
        log.info("Report {} created in area {}", savedReport.getId(), savedReport.getArea());
        return savedReport;
    }

    public Report findReportById(Long id) {
        return reportRepository.findById(id).orElseThrow(() -> new ReportNotFoundException(id));
    }

    public List<Report> findReports(String area, ReportStatus status, Category category, String sort) {
        String normalizedArea = area == null ? null : area.trim();
        return reportRepository.findAll(createSort(sort)).stream()
                .filter(report -> normalizedArea == null || normalizedArea.isEmpty()
                        || normalizedArea.equalsIgnoreCase(report.getArea()))
                .filter(report -> status == null || report.getStatus() == status)
                .filter(report -> category == null || report.getCategory() == category)
                .toList();
    }

    public Report updateStatus(Long id, ReportStatus newStatus) {
        Report report = findReportById(id);
        LocalDateTime now = LocalDateTime.now();

        report.setStatus(newStatus);
        report.setUpdatedAt(now);
        if (newStatus == ReportStatus.FIXED) {
            if (report.getFixedAt() == null) {
                report.setFixedAt(now);
            }
        } else {
            report.setFixedAt(null);
        }

        Report savedReport = reportRepository.save(report);
        log.info("Report {} status changed to {}", id, newStatus);
        return savedReport;
    }

    @Transactional
    public Report upvoteReport(Long id, String voterEmail) {
        String normalizedEmail = normalizeEmail(voterEmail);
        Report report = findReportById(id);
        if (upvoteRepository.existsByReportIdAndVoterEmailIgnoreCase(id, normalizedEmail)) {
            throw new DuplicateUpvoteException(normalizedEmail);
        }

        Upvote upvote = new Upvote();
        upvote.setReport(report);
        upvote.setVoterEmail(normalizedEmail);
        upvote.setCreatedAt(LocalDateTime.now());
        try {
            upvoteRepository.saveAndFlush(upvote);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateUpvoteException(normalizedEmail);
        }

        report.setUpvoteCount(report.getUpvoteCount() + 1);
        return reportRepository.save(report);
    }

    public Map<String, Map<String, Long>> getStats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ReportStatus status : ReportStatus.values()) {
            byStatus.put(status.name(), reportRepository.countByStatus(status));
        }

        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (Category category : Category.values()) {
            byCategory.put(category.name(), reportRepository.countByCategory(category));
        }

        return Map.of("byStatus", byStatus, "byCategory", byCategory);
    }

    private Sort createSort(String sort) {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "createdAt");
        if ("votes".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "upvoteCount").and(newestFirst);
        }
        return newestFirst;
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
