package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.TeamStats;

import java.util.List;

public interface TeamStatsService extends IService<TeamStats> {
    
    Page<TeamStats> getPage(Page<TeamStats> page, Long seasonId);
    
    List<TeamStats> getStandings(Long seasonId);
    
    TeamStats getTeamStatsBySeason(Long teamId, Long seasonId);
    
    List<TeamStats> getWinRateTrend(Long teamId, Long seasonId);
    
    void calculateTeamStats(TeamStats stats);
}
