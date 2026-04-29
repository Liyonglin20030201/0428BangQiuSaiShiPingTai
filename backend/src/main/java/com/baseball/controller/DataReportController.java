package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.entity.DataReport;
import com.baseball.service.DataReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class DataReportController {
    
    @Autowired
    private DataReportService dataReportService;

    @GetMapping("/page")
    public Result<Page<DataReport>> getReportPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer reportType,
            @RequestParam(required = false) Long seasonId) {
        Page<DataReport> page = dataReportService.getPage(
                new Page<>(current, size), reportType, seasonId
        );
        return Result.success(page);
    }

    @GetMapping("/{reportId}")
    public Result<DataReport> getReport(@PathVariable Long reportId) {
        DataReport report = dataReportService.getById(reportId);
        return Result.success(report);
    }

    @GetMapping("/{reportId}/data")
    public Result<Map<String, Object>> getReportData(@PathVariable Long reportId) {
        Map<String, Object> data = dataReportService.getReportData(reportId);
        return Result.success(data);
    }

    @PostMapping("/team/{teamId}")
    public Result<DataReport> generateTeamReport(
            @PathVariable Long teamId,
            @RequestParam(required = false) Long seasonId) {
        DataReport report = dataReportService.generateTeamReport(teamId, seasonId);
        return Result.success("报告生成中", report);
    }

    @PostMapping("/player/{playerId}")
    public Result<DataReport> generatePlayerReport(
            @PathVariable Long playerId,
            @RequestParam(required = false) Long seasonId) {
        DataReport report = dataReportService.generatePlayerReport(playerId, seasonId);
        return Result.success("报告生成中", report);
    }

    @PostMapping("/season/{seasonId}")
    public Result<DataReport> generateSeasonReport(@PathVariable Long seasonId) {
        DataReport report = dataReportService.generateSeasonReport(seasonId);
        return Result.success("报告生成中", report);
    }

    @PostMapping("/game/{scheduleId}")
    public Result<DataReport> generateGameReport(@PathVariable Long scheduleId) {
        DataReport report = dataReportService.generateGameReport(scheduleId);
        return Result.success("报告生成中", report);
    }

    @PostMapping("/{reportId}/regenerate")
    public Result<Void> regenerateReport(@PathVariable Long reportId) {
        dataReportService.regenerateReport(reportId);
        return Result.success();
    }
}
