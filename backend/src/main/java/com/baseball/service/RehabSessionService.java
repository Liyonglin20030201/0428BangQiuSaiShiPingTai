package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RehabSession;

import java.time.LocalDate;
import java.util.List;

public interface RehabSessionService extends IService<RehabSession> {
    
    Page<RehabSession> getPage(Page<RehabSession> page, Long rehabPlanId, Long playerId, LocalDate startDate, LocalDate endDate);
    
    List<RehabSession> getSessionsByPlan(Long rehabPlanId);
    
    List<RehabSession> getPlayerSessionsByDate(Long playerId, LocalDate date);
    
    RehabSession addSession(RehabSession session);
    
    void markSessionAsCompleted(Long sessionId);
    
    List<RehabSession> getSessionsByPhase(Long rehabPlanId, Integer phase);
}
