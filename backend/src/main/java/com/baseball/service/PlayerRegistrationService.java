package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.PlayerRegistration;

import java.util.List;

public interface PlayerRegistrationService extends IService<PlayerRegistration> {

    Page<PlayerRegistration> getPage(Page<PlayerRegistration> page, Long teamRegistrationId, Long seasonId, Integer status);

    List<PlayerRegistration> getByTeamRegistrationId(Long teamRegistrationId);

    PlayerRegistration addPlayer(PlayerRegistration player, Long teamRegistrationId);

    void removePlayer(Long id);

    void approvePlayer(Long id, String reviewComment);

    void rejectPlayer(Long id, String reviewComment);

    void batchAddPlayers(List<PlayerRegistration> players, Long teamRegistrationId);

    void submitAllPlayers(Long teamRegistrationId);

    boolean isPlayerNumberAvailable(Long teamRegistrationId, Integer playerNumber);

    boolean isPlayerRegisteredInSeason(Long seasonId, Long playerId);

    String generatePlayerCertificateNumber();

    void generatePlayerCertificate(Long id);

    void setCaptain(Long id);

    void unsetCaptain(Long id);
}
