package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.PlayerStats;

import java.util.List;

public interface PlayerStatsService extends IService<PlayerStats> {
    
    Page<PlayerStats> getPage(Page<PlayerStats> page, Long teamId, Long seasonId, String position);
    
    List<PlayerStats> getBattingRank(Long seasonId, Integer limit);
    
    List<PlayerStats> getPitchingRank(Long seasonId, Integer limit);
    
    PlayerStats getPlayerStatsBySeason(Long playerId, Long seasonId);
    
    List<PlayerStats> getPlayerCareerStats(Long playerId);
    
    void calculateStats(PlayerStats stats);
}
