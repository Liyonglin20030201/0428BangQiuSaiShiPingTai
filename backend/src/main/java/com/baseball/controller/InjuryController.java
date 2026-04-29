package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.entity.InjuryHistory;
import com.baseball.entity.InjuryRecord;
import com.baseball.entity.RehabPlan;
import com.baseball.entity.RehabSession;
import com.baseball.security.LoginUser;
import com.baseball.service.InjuryHistoryService;
import com.baseball.service.InjuryRecordService;
import com.baseball.service.RehabPlanService;
import com.baseball.service.RehabSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/injuries")
public class InjuryController {
    
    @Autowired
    private InjuryRecordService injuryRecordService;
    
    @Autowired
    private RehabPlanService rehabPlanService;
    
    @Autowired
    private RehabSessionService rehabSessionService;
    
    @Autowired
    private InjuryHistoryService injuryHistoryService;

    @GetMapping("/page")
    public Result<Page<InjuryRecord>> getInjuryPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) Long playerId,
            @RequestParam(required = false) Integer currentStatus,
            @RequestParam(required = false) Integer severity) {
        Page<InjuryRecord> page = injuryRecordService.getPage(
                new Page<>(current, size), teamId, playerId, currentStatus, severity
        );
        return Result.success(page);
    }

    @GetMapping("/{injuryId}")
    public Result<InjuryRecord> getInjury(@PathVariable Long injuryId) {
        InjuryRecord injury = injuryRecordService.getById(injuryId);
        return Result.success(injury);
    }

    @GetMapping("/player/{playerId}/active")
    public Result<List<InjuryRecord>> getPlayerActiveInjuries(@PathVariable Long playerId) {
        List<InjuryRecord> injuries = injuryRecordService.getPlayerActiveInjuries(playerId);
        return Result.success(injuries);
    }

    @GetMapping("/team/{teamId}/injured")
    public Result<List<InjuryRecord>> getTeamInjuredPlayers(@PathVariable Long teamId) {
        List<InjuryRecord> injuries = injuryRecordService.getTeamInjuredPlayers(teamId);
        return Result.success(injuries);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<InjuryRecord> createInjury(
            @RequestBody InjuryRecord injury,
            @AuthenticationPrincipal LoginUser loginUser) {
        InjuryRecord created = injuryRecordService.createInjury(injury, loginUser.getUser().getId());
        return Result.success("伤病记录创建成功", created);
    }

    @PutMapping("/{injuryId}/status")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> updateInjuryStatus(
            @PathVariable Long injuryId,
            @RequestParam Integer currentStatus) {
        injuryRecordService.updateInjuryStatus(injuryId, currentStatus);
        return Result.success();
    }

    @PutMapping("/{injuryId}/recover")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> markAsRecovered(@PathVariable Long injuryId) {
        injuryRecordService.markAsRecovered(injuryId);
        return Result.success();
    }

    @GetMapping("/availability/{playerId}")
    public Result<Boolean> checkPlayerAvailability(@PathVariable Long playerId) {
        boolean available = injuryRecordService.isPlayerAvailable(playerId);
        return Result.success(available);
    }

    @GetMapping("/player/{playerId}/history")
    public Result<Page<InjuryHistory>> getPlayerInjuryHistory(
            @PathVariable Long playerId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String bodyPart) {
        Page<InjuryHistory> page = injuryHistoryService.getPage(
                new Page<>(current, size), playerId, bodyPart
        );
        return Result.success(page);
    }

    @GetMapping("/rehab/plans/page")
    public Result<Page<RehabPlan>> getRehabPlanPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long playerId,
            @RequestParam(required = false) Integer status) {
        Page<RehabPlan> page = rehabPlanService.getPage(
                new Page<>(current, size), playerId, status
        );
        return Result.success(page);
    }

    @GetMapping("/rehab/plans/player/{playerId}")
    public Result<List<RehabPlan>> getPlayerRehabPlans(@PathVariable Long playerId) {
        List<RehabPlan> plans = rehabPlanService.getPlayerRehabPlans(playerId);
        return Result.success(plans);
    }

    @GetMapping("/rehab/plans/active/{playerId}")
    public Result<RehabPlan> getActiveRehabPlan(@PathVariable Long playerId) {
        RehabPlan plan = rehabPlanService.getActiveRehabPlan(playerId);
        return Result.success(plan);
    }

    @PostMapping("/rehab/plans")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<RehabPlan> createRehabPlan(
            @RequestBody RehabPlan plan,
            @AuthenticationPrincipal LoginUser loginUser) {
        RehabPlan created = rehabPlanService.createRehabPlan(plan, loginUser.getUser().getId());
        return Result.success("康复计划创建成功", created);
    }

    @PutMapping("/rehab/plans/{planId}/phase")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> updateRehabPhase(
            @PathVariable Long planId,
            @RequestParam Integer phase) {
        rehabPlanService.updateRehabPhase(planId, phase);
        return Result.success();
    }

    @PutMapping("/rehab/plans/{planId}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> completeRehabPlan(@PathVariable Long planId) {
        rehabPlanService.completeRehabPlan(planId);
        return Result.success();
    }

    @PutMapping("/rehab/plans/{planId}/pause")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> pauseRehabPlan(@PathVariable Long planId) {
        rehabPlanService.pauseRehabPlan(planId);
        return Result.success();
    }

    @PutMapping("/rehab/plans/{planId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> cancelRehabPlan(@PathVariable Long planId) {
        rehabPlanService.cancelRehabPlan(planId);
        return Result.success();
    }

    @GetMapping("/rehab/sessions/page")
    public Result<Page<RehabSession>> getRehabSessionPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long rehabPlanId,
            @RequestParam(required = false) Long playerId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<RehabSession> page = rehabSessionService.getPage(
                new Page<>(current, size), rehabPlanId, playerId, startDate, endDate
        );
        return Result.success(page);
    }

    @GetMapping("/rehab/sessions/plan/{planId}")
    public Result<List<RehabSession>> getSessionsByPlan(@PathVariable Long planId) {
        List<RehabSession> sessions = rehabSessionService.getSessionsByPlan(planId);
        return Result.success(sessions);
    }

    @PostMapping("/rehab/sessions")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<RehabSession> addSession(@RequestBody RehabSession session) {
        RehabSession created = rehabSessionService.addSession(session);
        return Result.success("训练记录添加成功", created);
    }

    @PutMapping("/rehab/sessions/{sessionId}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> markSessionAsCompleted(@PathVariable Long sessionId) {
        rehabSessionService.markSessionAsCompleted(sessionId);
        return Result.success();
    }
}
