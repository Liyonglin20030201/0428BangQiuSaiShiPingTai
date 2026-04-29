package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.HeatmapData;

import java.util.List;
import java.util.Map;

public interface HeatmapDataService extends IService<HeatmapData> {
    
    Page<HeatmapData> getPage(Page<HeatmapData> page, Long teamId, Long playerId, Long seasonId, Integer heatmapType);
    
    List<HeatmapData> getHeatmapByTeam(Long teamId, Long seasonId, Integer heatmapType);
    
    List<HeatmapData> getHeatmapByPlayer(Long playerId, Long seasonId, Integer heatmapType);
    
    List<Map<String, Object>> getAggregatedHeatmap(Long teamId, Long playerId, Long seasonId, Integer heatmapType);
    
    void batchAddHeatmapData(List<HeatmapData> dataList);
    
    void generateHeatmapFromGame(Long scheduleId);
    
    void generateHeatmapFromSeason(Long seasonId, Integer heatmapType);
    
    void generateHeatmapFromPlayer(Long playerId, Long seasonId, Integer heatmapType);
    
    void generateBatterHeatmap(Long playerId, Long seasonId);
    
    void generatePitcherHeatmap(Long playerId, Long seasonId);
    
    void generateDefenseHeatmap(Long teamId, Long seasonId);
    
    void generateBaseRunningHeatmap(Long playerId, Long seasonId);
    
    List<HeatmapData> calculateHeatmapPointsFromStats(
            Long teamId, Long playerId, Long seasonId, Integer heatmapType,
            Map<String, Object> statsData);
    
    void regenerateAllHeatmaps(Long seasonId);
    
    Map<String, Object> getHeatmapGenerationStatus(Long seasonId);
}
