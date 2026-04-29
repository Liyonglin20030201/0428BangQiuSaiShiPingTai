package com.baseball.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baseball.entity.Player;
import com.baseball.entity.PlayerRegistration;
import com.baseball.exception.BusinessException;
import com.baseball.mapper.PlayerMapper;
import com.baseball.mapper.PlayerRegistrationMapper;
import com.baseball.service.PlayerService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PlayerServiceImpl extends ServiceImpl<PlayerMapper, Player> implements PlayerService {

    @Autowired
    private PlayerRegistrationMapper playerRegistrationMapper;

    @Override
    public Page<Player> getPage(Page<Player> page, Long teamId, String playerName, Integer status) {
        LambdaQueryWrapper<Player> wrapper = new LambdaQueryWrapper<>();
        
        if (teamId != null) {
            wrapper.eq(Player::getTeamId, teamId);
        }
        
        if (StringUtils.hasText(playerName)) {
            wrapper.like(Player::getPlayerNumber, playerName);
        }
        
        if (status != null) {
            wrapper.eq(Player::getStatus, status);
        }
        
        wrapper.orderByDesc(Player::getCreateTime);
        
        return page(page, wrapper);
    }

    @Override
    public List<Player> getByTeamId(Long teamId) {
        return list(new LambdaQueryWrapper<Player>()
                .eq(Player::getTeamId, teamId)
                .eq(Player::getDeleted, 0)
                .orderByAsc(Player::getPlayerNumber));
    }

    @Override
    public Optional<Player> findByUserId(Long userId) {
        return Optional.ofNullable(getOne(new LambdaQueryWrapper<Player>()
                .eq(Player::getUserId, userId)
                .eq(Player::getDeleted, 0)));
    }

    @Override
    public Player createFromRegistration(Long playerRegistrationId) {
        PlayerRegistration registration = playerRegistrationMapper.selectById(playerRegistrationId);
        if (registration == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        if (registration.getTeamId() != null) {
            return createFromRegistration(registration, registration.getTeamId());
        }
        
        return createFromRegistration(registration, null);
    }

    @Override
    public Player createFromRegistration(PlayerRegistration registration, Long teamId) {
        Player player = null;
        
        if (registration.getPlayerId() != null) {
            player = getById(registration.getPlayerId());
        }
        
        if (player == null && registration.getUserId() != null) {
            player = findByUserId(registration.getUserId()).orElse(null);
        }
        
        if (player == null) {
            player = new Player();
            player.setUserId(registration.getUserId());
            player.setTeamId(teamId);
            player.setPlayerNumber(registration.getPlayerNumber());
            player.setPosition(registration.getPosition());
            player.setBattingAvg(new BigDecimal("0.000"));
            player.setEra(new BigDecimal("99.99"));
            player.setStatus(1);
            
            save(player);
        } else {
            if (teamId != null) {
                player.setTeamId(teamId);
            }
            if (registration.getPlayerNumber() != null) {
                player.setPlayerNumber(registration.getPlayerNumber());
            }
            if (StringUtils.hasText(registration.getPosition())) {
                player.setPosition(registration.getPosition());
            }
            
            updateById(player);
        }
        
        registration.setPlayerId(player.getId());
        playerRegistrationMapper.updateById(registration);
        
        return player;
    }

    @Override
    public Player updateFromRegistration(Long playerId, Long playerRegistrationId) {
        Player player = getById(playerId);
        if (player == null) {
            throw new BusinessException("球员不存在");
        }
        
        PlayerRegistration registration = playerRegistrationMapper.selectById(playerRegistrationId);
        if (registration == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        if (registration.getPlayerNumber() != null) {
            player.setPlayerNumber(registration.getPlayerNumber());
        }
        if (StringUtils.hasText(registration.getPosition())) {
            player.setPosition(registration.getPosition());
        }
        
        updateById(player);
        
        return player;
    }

    @Override
    public void batchCreateFromRegistrations(List<Long> playerRegistrationIds, Long teamId) {
        for (Long registrationId : playerRegistrationIds) {
            try {
                createFromRegistration(registrationId, teamId);
            } catch (Exception e) {
                throw new BusinessException("创建球员失败: " + e.getMessage());
            }
        }
    }

    @Override
    public boolean isPlayerNumberAvailable(Long teamId, Integer playerNumber) {
        if (teamId == null || playerNumber == null) {
            return true;
        }
        
        return count(new LambdaQueryWrapper<Player>()
                .eq(Player::getTeamId, teamId)
                .eq(Player::getPlayerNumber, playerNumber)
                .eq(Player::getDeleted, 0)) == 0;
    }
}
