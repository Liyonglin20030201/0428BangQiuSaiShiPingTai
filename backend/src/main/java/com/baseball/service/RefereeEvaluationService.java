package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RefereeEvaluation;

import java.util.List;
import java.util.Map;

public interface RefereeEvaluationService extends IService<RefereeEvaluation> {

    Page<RefereeEvaluation> getPage(Page<RefereeEvaluation> page, Long refereeId, Long scheduleId, Integer evaluatorType);

    List<RefereeEvaluation> getByRefereeId(Long refereeId);

    List<RefereeEvaluation> getByScheduleId(Long scheduleId);

    RefereeEvaluation createEvaluation(RefereeEvaluation evaluation, Long evaluatorId, Integer evaluatorType);

    RefereeEvaluation createSystemEvaluation(Long scheduleId, Long refereeId, Long assignmentId,
                                               Integer keyCallAccuracy, Integer keyCallTotal,
                                               Integer controversialCalls);

    Map<String, Object> getRefereeStats(Long refereeId);

    java.math.BigDecimal calculateOverallScore(RefereeEvaluation evaluation);

    boolean hasEvaluated(Long scheduleId, Long refereeId, Integer evaluatorType);

    List<RefereeEvaluation> getPendingEvaluations(Long refereeId);
}
