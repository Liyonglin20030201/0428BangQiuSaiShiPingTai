package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.entity.RefereeAssignment;
import com.baseball.entity.RefereeConflict;
import com.baseball.entity.RefereeEvaluation;
import com.baseball.entity.RefereeInfo;
import com.baseball.entity.RefereeRecommendation;
import com.baseball.service.RefereeAssignmentService;
import com.baseball.service.RefereeConflictService;
import com.baseball.service.RefereeEvaluationService;
import com.baseball.service.RefereeInfoService;
import com.baseball.service.RefereeRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/referees")
public class RefereeController {

    @Autowired
    private RefereeInfoService refereeInfoService;

    @Autowired
    private RefereeAssignmentService assignmentService;

    @Autowired
    private RefereeConflictService conflictService;

    @Autowired
    private RefereeEvaluationService evaluationService;

    @Autowired
    private RefereeRecommendationService recommendationService;

    @GetMapping
    public Result<Page<RefereeInfo>> getRefereeList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer refereeLevel,
            @RequestParam(required = false) Integer availabilityStatus) {
        Page<RefereeInfo> page = new Page<>(pageNum, pageSize);
        Page<RefereeInfo> result = refereeInfoService.getPage(page, refereeLevel, availabilityStatus);
        return Result.success(result);
    }

    @GetMapping("/available")
    public Result<List<RefereeInfo>> getAvailableReferees() {
        List<RefereeInfo> list = refereeInfoService.getAvailableReferees();
        return Result.success(list);
    }

    @GetMapping("/top")
    public Result<List<RefereeInfo>> getTopReferees(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<RefereeInfo> list = refereeInfoService.getTopReferees(limit);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<RefereeInfo> getRefereeInfo(@PathVariable Long id) {
        RefereeInfo referee = refereeInfoService.getById(id);
        return Result.success(referee);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<RefereeInfo> createOrUpdateReferee(@RequestBody RefereeInfo refereeInfo) {
        RefereeInfo result = refereeInfoService.createOrUpdate(refereeInfo);
        return Result.success(result);
    }

    @PutMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Void> updateAvailability(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Integer status = (Integer) params.get("status");
        String reason = (String) params.get("reason");
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        refereeInfoService.updateAvailability(id, status, reason, startDate, endDate);
        return Result.success();
    }

    @GetMapping("/assignments")
    public Result<Page<RefereeAssignment>> getAssignmentPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(required = false) Long refereeId,
            @RequestParam(required = false) Integer status) {
        Page<RefereeAssignment> page = new Page<>(pageNum, pageSize);
        Page<RefereeAssignment> result = assignmentService.getPage(page, scheduleId, refereeId, status);
        return Result.success(result);
    }

    @GetMapping("/assignments/schedule/{scheduleId}")
    public Result<List<RefereeAssignment>> getAssignmentsBySchedule(@PathVariable Long scheduleId) {
        List<RefereeAssignment> list = assignmentService.getByScheduleId(scheduleId);
        return Result.success(list);
    }

    @GetMapping("/assignments/referee/{refereeId}")
    public Result<List<RefereeAssignment>> getAssignmentsByReferee(@PathVariable Long refereeId) {
        List<RefereeAssignment> list = assignmentService.getByRefereeId(refereeId);
        return Result.success(list);
    }

    @PostMapping("/assignments")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<RefereeAssignment> assignReferee(@RequestBody Map<String, Object> params) {
        Long scheduleId = Long.valueOf(params.get("scheduleId").toString());
        Long refereeId = Long.valueOf(params.get("refereeId").toString());
        Integer roleType = (Integer) params.get("roleType");
        RefereeAssignment result = assignmentService.assignReferee(scheduleId, refereeId, roleType, 1L);
        return Result.success(result);
    }

    @PostMapping("/assignments/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> batchAssignReferees(@RequestBody Map<String, Object> params) {
        Long scheduleId = Long.valueOf(params.get("scheduleId").toString());
        @SuppressWarnings("unchecked")
        Map<Integer, Long> roleRefereeMap = (Map<Integer, Long>) params.get("roleRefereeMap");
        assignmentService.batchAssignReferees(scheduleId, roleRefereeMap, 1L);
        return Result.success();
    }

    @PostMapping("/assignments/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Void> confirmAssignment(@PathVariable Long id) {
        assignmentService.confirmAssignment(id);
        return Result.success();
    }

    @PostMapping("/assignments/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Void> rejectAssignment(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String reason = params.get("reason");
        assignmentService.rejectAssignment(id, reason);
        return Result.success();
    }

    @PostMapping("/assignments/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> cancelAssignment(@PathVariable Long id) {
        assignmentService.cancelAssignment(id);
        return Result.success();
    }

    @GetMapping("/conflicts")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<RefereeConflict>> getUnresolvedConflicts() {
        List<RefereeConflict> list = conflictService.getUnresolvedConflicts();
        return Result.success(list);
    }

    @GetMapping("/conflicts/referee/{refereeId}")
    public Result<List<RefereeConflict>> getConflictsByReferee(@PathVariable Long refereeId) {
        List<RefereeConflict> list = conflictService.getByRefereeId(refereeId);
        return Result.success(list);
    }

    @PostMapping("/conflicts/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> resolveConflict(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String resolveMethod = params.get("resolveMethod");
        conflictService.resolveConflict(id, resolveMethod);
        return Result.success();
    }

    @GetMapping("/recommendations/schedule/{scheduleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<RefereeRecommendation>> getRecommendations(@PathVariable Long scheduleId) {
        List<RefereeRecommendation> list = recommendationService.getByScheduleId(scheduleId);
        if (list.isEmpty()) {
            list = recommendationService.generateRecommendations(scheduleId);
        }
        return Result.success(list);
    }

    @GetMapping("/recommendations/schedule/{scheduleId}/role/{roleType}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<RefereeRecommendation>> getRecommendationsByRole(
            @PathVariable Long scheduleId,
            @PathVariable Integer roleType) {
        List<RefereeRecommendation> list = recommendationService.getRecommendationsForRole(scheduleId, roleType);
        return Result.success(list);
    }

    @GetMapping("/evaluations")
    public Result<Page<RefereeEvaluation>> getEvaluationPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long refereeId,
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(required = false) Integer evaluatorType) {
        Page<RefereeEvaluation> page = new Page<>(pageNum, pageSize);
        Page<RefereeEvaluation> result = evaluationService.getPage(page, refereeId, scheduleId, evaluatorType);
        return Result.success(result);
    }

    @GetMapping("/evaluations/referee/{refereeId}")
    public Result<List<RefereeEvaluation>> getEvaluationsByReferee(@PathVariable Long refereeId) {
        List<RefereeEvaluation> list = evaluationService.getByRefereeId(refereeId);
        return Result.success(list);
    }

    @GetMapping("/evaluations/schedule/{scheduleId}")
    public Result<List<RefereeEvaluation>> getEvaluationsBySchedule(@PathVariable Long scheduleId) {
        List<RefereeEvaluation> list = evaluationService.getByScheduleId(scheduleId);
        return Result.success(list);
    }

    @PostMapping("/evaluations")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<RefereeEvaluation> createEvaluation(@RequestBody RefereeEvaluation evaluation) {
        RefereeEvaluation result = evaluationService.createEvaluation(evaluation, 1L, 0);
        return Result.success(result);
    }

    @GetMapping("/stats/{refereeId}")
    public Result<Map<String, Object>> getRefereeStats(@PathVariable Long refereeId) {
        Map<String, Object> stats = evaluationService.getRefereeStats(refereeId);
        return Result.success(stats);
    }
}
