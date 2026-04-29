package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerService extends IService<Player> {

    Page<Player> getPage(Page<Player> page, Long teamId, String playerName, Integer status);

    List<Player> getByTeamId(Long teamId);

    Optional<Player> findByUserId(Long userId);

    Player createFromRegistration(Long playerRegistrationId);

    Player createFromRegistration(PlayerRegistration registration, Long teamId);

    Player updateFromRegistration(Long playerId, Long playerRegistrationId);

    void batchCreateFromRegistrations(List<Long> playerRegistrationIds, Long teamId);

    boolean isPlayerNumberAvailable(Long teamId, Integer playerNumber);
}
