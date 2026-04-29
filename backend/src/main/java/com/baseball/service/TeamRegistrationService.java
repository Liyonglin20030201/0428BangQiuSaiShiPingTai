package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.TeamRegistration;

import java.util.List;

public interface TeamRegistrationService extends IService<TeamRegistration> {

    Page<TeamRegistration> getPage(Page<TeamRegistration> page, Long seasonId, Integer status);

    List<TeamRegistration> getBySeasonId(Long seasonId);

    List<TeamRegistration> getPendingList();

    TeamRegistration submitApplication(TeamRegistration registration, Long userId);

    TeamRegistration saveDraft(TeamRegistration registration, Long userId);

    void withdrawApplication(Long id);

    void approveApplication(Long id, Long reviewBy, String reviewComment);

    void rejectApplication(Long id, Long reviewBy, String reviewComment);

    void requestMoreInfo(Long id, Long reviewBy, String reviewComment);

    void updatePlayerCount(Long teamRegistrationId);

    String generateCertificateNumber();

    void generateCertificate(Long id);

    boolean canSubmit(Long seasonId);

    boolean isTeamNameExists(Long seasonId, String teamName);
}
