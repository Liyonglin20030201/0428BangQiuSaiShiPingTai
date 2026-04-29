package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.Team;

import java.util.List;
import java.util.Optional;

public interface TeamService extends IService<Team> {

    Page<Team> getPage(Page<Team> page, String teamName, Integer status);

    List<Team> getAllActiveTeams();

    Optional<Team> findByName(String teamName);

    Team createFromRegistration(Long teamRegistrationId);

    Team createFromRegistration(TeamRegistration registration);

    Team updateFromRegistration(Long teamId, Long teamRegistrationId);

    boolean existsByName(String teamName);
}
