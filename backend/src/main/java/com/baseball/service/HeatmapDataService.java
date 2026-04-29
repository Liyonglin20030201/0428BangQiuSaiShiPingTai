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
}
