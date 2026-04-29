package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RehabPlan;

import java.util.List;

public interface RehabPlanService extends IService<RehabPlan> {
    
    Page<RehabPlan> getPage(Page<RehabPlan> page, Long playerId, Integer status);
    
    List<RehabPlan> getPlayerRehabPlans(Long playerId);
    
    RehabPlan getActiveRehabPlan(Long playerId);
    
    RehabPlan createRehabPlan(RehabPlan plan, Long userId);
    
    void updateRehabPhase(Long planId, Integer phase);
    
    void completeRehabPlan(Long planId);
    
    void pauseRehabPlan(Long planId);
    
    void cancelRehabPlan(Long planId);
    
    void updateProgress(Long planId);
}
