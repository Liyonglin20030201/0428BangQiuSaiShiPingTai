package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.entity.PlayerRegistration;
import com.baseball.entity.RegistrationAuditLog;
import com.baseball.entity.TeamRegistration;
import com.baseball.service.PlayerRegistrationService;
import com.baseball.service.RegistrationAuditLogService;
import com.baseball.service.TeamRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    @Autowired
    private TeamRegistrationService teamRegistrationService;

    @Autowired
    private PlayerRegistrationService playerRegistrationService;

    @Autowired
    private RegistrationAuditLogService auditLogService;

    @GetMapping("/teams")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Page<TeamRegistration>> getTeamRegistrationPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) Integer status) {
        Page<TeamRegistration> page = new Page<>(pageNum, pageSize);
        Page<TeamRegistration> result = teamRegistrationService.getPage(page, seasonId, status);
        return Result.success(result);
    }

    @GetMapping("/teams/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<TeamRegistration>> getPendingTeamRegistrations() {
        List<TeamRegistration> list = teamRegistrationService.getPendingList();
        return Result.success(list);
    }

    @GetMapping("/teams/{id}")
    public Result<TeamRegistration> getTeamRegistration(@PathVariable Long id) {
        TeamRegistration registration = teamRegistrationService.getById(id);
        return Result.success(registration);
    }

    @PostMapping("/teams/draft")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<TeamRegistration> saveTeamDraft(@RequestBody TeamRegistration registration) {
        TeamRegistration result = teamRegistrationService.saveDraft(registration, 1L);
        return Result.success(result);
    }

    @PostMapping("/teams/submit")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<TeamRegistration> submitTeamApplication(@RequestBody TeamRegistration registration) {
        TeamRegistration result = teamRegistrationService.submitApplication(registration, 1L);
        return Result.success(result);
    }

    @PostMapping("/teams/{id}/withdraw")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> withdrawTeamApplication(@PathVariable Long id) {
        teamRegistrationService.withdrawApplication(id);
        return Result.success();
    }

    @PostMapping("/teams/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approveTeamApplication(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> params) {
        String reviewComment = params != null ? params.get("reviewComment") : null;
        teamRegistrationService.approveApplication(id, 1L, reviewComment);
        return Result.success();
    }

    @PostMapping("/teams/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> rejectTeamApplication(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String reviewComment = params.get("reviewComment");
        teamRegistrationService.rejectApplication(id, 1L, reviewComment);
        return Result.success();
    }

    @PostMapping("/teams/{id}/request-more")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> requestMoreInfo(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String reviewComment = params.get("reviewComment");
        teamRegistrationService.requestMoreInfo(id, 1L, reviewComment);
        return Result.success();
    }

    @PostMapping("/teams/{id}/certificate")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generateCertificate(@PathVariable Long id) {
        teamRegistrationService.generateCertificate(id);
        return Result.success();
    }

    @GetMapping("/teams/{id}/players")
    public Result<List<PlayerRegistration>> getPlayersByTeamRegistration(@PathVariable Long id) {
        List<PlayerRegistration> players = playerRegistrationService.getByTeamRegistrationId(id);
        return Result.success(players);
    }

    @PostMapping("/teams/{teamRegistrationId}/players")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<PlayerRegistration> addPlayer(
            @PathVariable Long teamRegistrationId,
            @RequestBody PlayerRegistration player) {
        PlayerRegistration result = playerRegistrationService.addPlayer(player, teamRegistrationId);
        return Result.success(result);
    }

    @PostMapping("/teams/{teamRegistrationId}/players/batch")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> batchAddPlayers(
            @PathVariable Long teamRegistrationId,
            @RequestBody List<PlayerRegistration> players) {
        playerRegistrationService.batchAddPlayers(players, teamRegistrationId);
        return Result.success();
    }

    @DeleteMapping("/players/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> removePlayer(@PathVariable Long id) {
        playerRegistrationService.removePlayer(id);
        return Result.success();
    }

    @PostMapping("/players/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approvePlayer(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> params) {
        String reviewComment = params != null ? params.get("reviewComment") : null;
        playerRegistrationService.approvePlayer(id, reviewComment);
        return Result.success();
    }

    @PostMapping("/players/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> rejectPlayer(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String reviewComment = params.get("reviewComment");
        playerRegistrationService.rejectPlayer(id, reviewComment);
        return Result.success();
    }

    @PostMapping("/players/{id}/captain")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> setCaptain(@PathVariable Long id) {
        playerRegistrationService.setCaptain(id);
        return Result.success();
    }

    @DeleteMapping("/players/{id}/captain")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> unsetCaptain(@PathVariable Long id) {
        playerRegistrationService.unsetCaptain(id);
        return Result.success();
    }

    @GetMapping("/teams/{id}/audit-log")
    public Result<List<RegistrationAuditLog>> getTeamAuditLog(@PathVariable Long id) {
        List<RegistrationAuditLog> logs = auditLogService.getByTeamRegistration(id);
        return Result.success(logs);
    }

    @GetMapping("/players/{id}/audit-log")
    public Result<List<RegistrationAuditLog>> getPlayerAuditLog(@PathVariable Long id) {
        List<RegistrationAuditLog> logs = auditLogService.getByPlayerRegistration(id);
        return Result.success(logs);
    }
}
