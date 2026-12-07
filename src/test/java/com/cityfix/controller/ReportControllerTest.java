package com.cityfix.controller;

import com.cityfix.dto.CreateReportRequest;
import com.cityfix.exception.ReportNotFoundException;
import com.cityfix.model.Category;
import com.cityfix.model.Report;
import com.cityfix.model.ReportStatus;
import com.cityfix.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    @Test
    void createReportReturns201() throws Exception {
        Report report = new Report();
        report.setId(1L);
        report.setTitle("Pothole");
        report.setCategory(Category.POTHOLE);
        report.setStatus(ReportStatus.REPORTED);
        when(reportService.createReport(any(CreateReportRequest.class))).thenReturn(report);

        String json = """
                {
                  "title": "Pothole",
                  "description": "Deep hole in the road",
                  "category": "POTHOLE",
                  "area": "Downtown",
                  "address": "Main St near no. 42",
                  "reporterName": "Ana",
                  "reporterEmail": "ana@example.com"
                }
                """;

        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("REPORTED"));
    }

    @Test
    void getMissingReportReturns404() throws Exception {
        when(reportService.findReportById(99L)).thenThrow(new ReportNotFoundException(99L));

        mockMvc.perform(get("/api/reports/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Report with id 99 not found"));
    }

    @Test
    void createReportWithoutTitleReturns400() throws Exception {
        String json = """
                {
                  "description": "Deep hole in the road",
                  "category": "POTHOLE",
                  "area": "Downtown",
                  "reporterName": "Ana",
                  "reporterEmail": "ana@example.com"
                }
                """;

        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void listReportsUsesDefaultPaginationAndReturnsPageMetadata() throws Exception {
        Report report = new Report();
        report.setId(1L);
        report.setTitle("Pothole");
        report.setCategory(Category.POTHOLE);
        report.setStatus(ReportStatus.REPORTED);
        PageImpl<Report> page = new PageImpl<>(List.of(report), PageRequest.of(0, 6), 8);

        when(reportService.findReports(isNull(), isNull(), isNull(), eq("newest"),
                eq(ReportService.DEFAULT_PAGE), eq(ReportService.DEFAULT_PAGE_SIZE)))
                .thenReturn(page);

        mockMvc.perform(get("/api/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Pothole"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(6))
                .andExpect(jsonPath("$.totalElements").value(8))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.hasNext").value(true));
    }

    @Test
    void listReportsForwardsFiltersSortAndPaginationParameters() throws Exception {
        Report report = new Report();
        report.setId(3L);
        report.setTitle("Deep pothole");
        PageImpl<Report> page = new PageImpl<>(List.of(report), PageRequest.of(1, 2), 3);

        when(reportService.findReports(eq("Downtown"), eq(ReportStatus.REPORTED), eq(Category.POTHOLE),
                eq("votes"), eq(1), eq(2)))
                .thenReturn(page);

        mockMvc.perform(get("/api/reports")
                        .param("area", "Downtown")
                        .param("status", "REPORTED")
                        .param("category", "POTHOLE")
                        .param("sort", "votes")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(3))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void listReportsWithInvalidPaginationReturns400() throws Exception {
        when(reportService.findReports(isNull(), isNull(), isNull(), eq("newest"), eq(-1), eq(6)))
                .thenThrow(new IllegalArgumentException("page must not be negative"));

        mockMvc.perform(get("/api/reports").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("page must not be negative"));
    }
}
