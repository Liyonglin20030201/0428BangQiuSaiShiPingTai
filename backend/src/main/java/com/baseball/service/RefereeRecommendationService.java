package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RefereeRecommendation;

import java.util.List;
import java.util.Map;

public interface RefereeRecommendationService extends IService<RefereeRecommendation> {

    Page<RefereeRecommendation> getPage(Page<RefereeRecommendation> page, Long scheduleId);

    List<RefereeRecommendation> getByScheduleId(Long scheduleId);

    List<RefereeRecommendation> generateRecommendations(Long scheduleId);

    List<RefereeRecommendation> getRecommendationsForRole(Long scheduleId, Integer roleType);

    Map<String, Object> calculateRefereeScore(Long refereeId, Long scheduleId, Integer roleType);

    void markAsSelected(Long id);

    List<Long> getBestReferees(Long scheduleId, Integer roleType, int limit);

    java.math.BigDecimal calculateAvailabilityScore(Long refereeId, String gameDate);

    java.math.BigDecimal calculatePerformanceScore(Long refereeId);

    java.math.BigDecimal calculateLevelScore(Integer level);

    java.math.BigDecimal calculateSpecialtyScore(String specialty, Integer roleType);

    java.math.BigDecimal calculateFatigueScore(Long refereeId, String gameDate);
}
