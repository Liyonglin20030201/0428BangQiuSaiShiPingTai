package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.DataReport;

import java.util.Map;

public interface DataReportService extends IService<DataReport> {
    
    Page<DataReport> getPage(Page<DataReport> page, Integer reportType, Long seasonId);
    
    DataReport generateTeamReport(Long teamId, Long seasonId);
    
    DataReport generatePlayerReport(Long playerId, Long seasonId);
    
    DataReport generateSeasonReport(Long seasonId);
    
    DataReport generateGameReport(Long scheduleId);
    
    Map<String, Object> getReportData(Long reportId);
    
    void regenerateReport(Long reportId);
}
