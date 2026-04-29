package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.GameTrend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface GameTrendService extends IService<GameTrend> {
    
    Page<GameTrend> getPage(Page<GameTrend> page, Long teamId, Long seasonId, LocalDate startDate, LocalDate endDate);
    
    List<GameTrend> getTeamRecentGames(Long teamId, Long seasonId, Integer limit);
    
    Map<String, Object> getTeamGameAnalysis(Long teamId, Long seasonId);
    
    List<Map<String, Object>> getScoreComparison(Long homeTeamId, Long awayTeamId, Long seasonId);
    
    void generateTrendFromSchedule(Long scheduleId);
}
