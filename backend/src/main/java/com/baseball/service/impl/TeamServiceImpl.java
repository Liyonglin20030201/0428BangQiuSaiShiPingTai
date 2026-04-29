package com.baseball.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baseball.entity.Team;
import com.baseball.entity.TeamRegistration;
import com.baseball.exception.BusinessException;
import com.baseball.mapper.TeamMapper;
import com.baseball.mapper.TeamRegistrationMapper;
import com.baseball.service.TeamService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
public class TeamServiceImpl extends ServiceImpl<TeamMapper, Team> implements TeamService {

    @Autowired
    private TeamRegistrationMapper teamRegistrationMapper;

    @Override
    public Page<Team> getPage(Page<Team> page, String teamName, Integer status) {
        LambdaQueryWrapper<Team> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(teamName)) {
            wrapper.like(Team::getTeamName, teamName);
        }
        
        if (status != null) {
            wrapper.eq(Team::getStatus, status);
        }
        
        wrapper.orderByDesc(Team::getCreateTime);
        
        return page(page, wrapper);
    }

    @Override
    public java.util.List<Team> getAllActiveTeams() {
        return list(new LambdaQueryWrapper<Team>()
                .eq(Team::getStatus, 1)
                .eq(Team::getDeleted, 0)
                .orderByDesc(Team::getCreateTime));
    }

    @Override
    public Optional<Team> findByName(String teamName) {
        return Optional.ofNullable(getOne(new LambdaQueryWrapper<Team>()
                .eq(Team::getTeamName, teamName)
                .eq(Team::getDeleted, 0)));
    }

    @Override
    public Team createFromRegistration(Long teamRegistrationId) {
        TeamRegistration registration = teamRegistrationMapper.selectById(teamRegistrationId);
        if (registration == null) {
            throw new BusinessException("球队报名记录不存在");
        }
        
        return createFromRegistration(registration);
    }

    @Override
    public Team createFromRegistration(TeamRegistration registration) {
        Optional<Team> existingTeam = findByName(registration.getTeamName());
        if (existingTeam.isPresent()) {
            return existingTeam.get();
        }
        
        Team team = new Team();
        team.setTeamName(registration.getTeamName());
        team.setTeamLogo(registration.getTeamLogo());
        team.setCity(registration.getCity());
        team.setCoachId(registration.getCoachId());
        team.setDescription("球队注册自报名系统：" + registration.getTeamName());
        team.setStatus(1);
        team.setCreateBy(registration.getCoachId());
        
        save(team);
        
        registration.setTeamId(team.getId());
        teamRegistrationMapper.updateById(registration);
        
        return team;
    }

    @Override
    public Team updateFromRegistration(Long teamId, Long teamRegistrationId) {
        Team team = getById(teamId);
        if (team == null) {
            throw new BusinessException("球队不存在");
        }
        
        TeamRegistration registration = teamRegistrationMapper.selectById(teamRegistrationId);
        if (registration == null) {
            throw new BusinessException("球队报名记录不存在");
        }
        
        if (StringUtils.hasText(registration.getTeamLogo())) {
            team.setTeamLogo(registration.getTeamLogo());
        }
        if (StringUtils.hasText(registration.getCity())) {
            team.setCity(registration.getCity());
        }
        if (registration.getCoachId() != null) {
            team.setCoachId(registration.getCoachId());
        }
        
        updateById(team);
        
        return team;
    }

    @Override
    public boolean existsByName(String teamName) {
        return count(new LambdaQueryWrapper<Team>()
                .eq(Team::getTeamName, teamName)
                .eq(Team::getDeleted, 0)) > 0;
    }
}
