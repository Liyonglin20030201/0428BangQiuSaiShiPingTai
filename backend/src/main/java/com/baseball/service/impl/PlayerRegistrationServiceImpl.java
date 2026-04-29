package com.baseball.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baseball.entity.Player;
import com.baseball.entity.PlayerRegistration;
import com.baseball.entity.TeamRegistration;
import com.baseball.exception.BusinessException;
import com.baseball.mapper.PlayerRegistrationMapper;
import com.baseball.mapper.TeamRegistrationMapper;
import com.baseball.service.PlayerRegistrationService;
import com.baseball.service.PlayerService;
import com.baseball.service.RegistrationAuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class PlayerRegistrationServiceImpl extends ServiceImpl<PlayerRegistrationMapper, PlayerRegistration> implements PlayerRegistrationService {

    @Autowired
    private TeamRegistrationMapper teamRegistrationMapper;

    @Autowired
    private PlayerService playerService;

    @Autowired
    private RegistrationAuditLogService auditLogService;

    @Override
    public Page<PlayerRegistration> getPage(Page<PlayerRegistration> page, Long teamRegistrationId, Long seasonId, Integer status) {
        LambdaQueryWrapper<PlayerRegistration> wrapper = new LambdaQueryWrapper<>();
        
        if (teamRegistrationId != null) {
            wrapper.eq(PlayerRegistration::getTeamRegistrationId, teamRegistrationId);
        }
        
        if (seasonId != null) {
            wrapper.eq(PlayerRegistration::getSeasonId, seasonId);
        }
        
        if (status != null) {
            wrapper.eq(PlayerRegistration::getStatus, status);
        }
        
        wrapper.orderByAsc(PlayerRegistration::getPlayerNumber);
        
        return page(page, wrapper);
    }

    @Override
    public List<PlayerRegistration> getByTeamRegistrationId(Long teamRegistrationId) {
        return list(new LambdaQueryWrapper<PlayerRegistration>()
                .eq(PlayerRegistration::getTeamRegistrationId, teamRegistrationId)
                .eq(PlayerRegistration::getDeleted, 0)
                .orderByAsc(PlayerRegistration::getPlayerNumber));
    }

    @Override
    public PlayerRegistration addPlayer(PlayerRegistration player, Long teamRegistrationId) {
        TeamRegistration teamRegistration = teamRegistrationMapper.selectById(teamRegistrationId);
        if (teamRegistration == null) {
            throw new BusinessException("球队报名记录不存在");
        }
        
        if (player.getPlayerNumber() != null) {
            if (!isPlayerNumberAvailable(teamRegistrationId, player.getPlayerNumber())) {
                throw new BusinessException("球衣号码已被使用");
            }
        }
        
        player.setTeamRegistrationId(teamRegistrationId);
        player.setSeasonId(teamRegistration.getSeasonId());
        player.setStatus(PlayerRegistration.STATUS_DRAFT);
        player.setIsCaptain(0);
        
        save(player);
        
        updateTeamPlayerCount(teamRegistrationId);
        
        return player;
    }

    @Override
    public void removePlayer(Long id) {
        PlayerRegistration player = getById(id);
        if (player == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        if (player.getStatus() == PlayerRegistration.STATUS_APPROVED) {
            throw new BusinessException("已审核通过的球员不能删除");
        }
        
        removeById(id);
        
        updateTeamPlayerCount(player.getTeamRegistrationId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvePlayer(Long id, String reviewComment) {
        PlayerRegistration player = getById(id);
        if (player == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        if (player.getStatus() != PlayerRegistration.STATUS_PENDING) {
            throw new BusinessException("只有待审核状态的球员可以审核");
        }
        
        player.setStatus(PlayerRegistration.STATUS_APPROVED);
        player.setReviewComment(reviewComment);
        
        if (!StringUtils.hasText(player.getCertificateNumber())) {
            player.setCertificateNumber(generatePlayerCertificateNumber());
        }
        
        updateById(player);
        
        auditLogService.logPlayerAction(id, RegistrationAuditLogServiceImpl.ACTION_APPROVE, null, 
                reviewComment != null ? reviewComment : "审核通过");
        
        updateTeamPlayerCount(player.getTeamRegistrationId());
    }

    @Override
    public void rejectPlayer(Long id, String reviewComment) {
        PlayerRegistration player = getById(id);
        if (player == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        if (player.getStatus() != PlayerRegistration.STATUS_PENDING) {
            throw new BusinessException("只有待审核状态的球员可以审核");
        }
        
        if (!StringUtils.hasText(reviewComment)) {
            throw new BusinessException("请说明驳回原因");
        }
        
        player.setStatus(PlayerRegistration.STATUS_REJECTED);
        player.setReviewComment(reviewComment);
        
        updateById(player);
        
        auditLogService.logPlayerAction(id, RegistrationAuditLogServiceImpl.ACTION_REJECT, null, reviewComment);
        
        updateTeamPlayerCount(player.getTeamRegistrationId());
    }

    @Override
    public void batchAddPlayers(List<PlayerRegistration> players, Long teamRegistrationId) {
        TeamRegistration teamRegistration = teamRegistrationMapper.selectById(teamRegistrationId);
        if (teamRegistration == null) {
            throw new BusinessException("球队报名记录不存在");
        }
        
        for (PlayerRegistration player : players) {
            player.setTeamRegistrationId(teamRegistrationId);
            player.setSeasonId(teamRegistration.getSeasonId());
            player.setStatus(PlayerRegistration.STATUS_DRAFT);
            if (player.getIsCaptain() == null) {
                player.setIsCaptain(0);
            }
        }
        
        saveBatch(players);
        
        updateTeamPlayerCount(teamRegistrationId);
    }

    @Override
    public void submitAllPlayers(Long teamRegistrationId) {
        List<PlayerRegistration> players = getByTeamRegistrationId(teamRegistrationId);
        
        for (PlayerRegistration player : players) {
            if (player.getStatus() == PlayerRegistration.STATUS_DRAFT) {
                player.setStatus(PlayerRegistration.STATUS_PENDING);
                auditLogService.logPlayerAction(player.getId(), RegistrationAuditLogServiceImpl.ACTION_SUBMIT, null, "提交审核");
            }
        }
        
        updateBatchById(players);
    }

    @Override
    public boolean isPlayerNumberAvailable(Long teamRegistrationId, Integer playerNumber) {
        if (playerNumber == null) {
            return true;
        }
        
        return count(new LambdaQueryWrapper<PlayerRegistration>()
                .eq(PlayerRegistration::getTeamRegistrationId, teamRegistrationId)
                .eq(PlayerRegistration::getPlayerNumber, playerNumber)
                .eq(PlayerRegistration::getDeleted, 0)) == 0;
    }

    @Override
    public boolean isPlayerRegisteredInSeason(Long seasonId, Long playerId) {
        if (playerId == null) {
            return false;
        }
        
        return count(new LambdaQueryWrapper<PlayerRegistration>()
                .eq(PlayerRegistration::getSeasonId, seasonId)
                .eq(PlayerRegistration::getPlayerId, playerId)
                .eq(PlayerRegistration::getDeleted, 0)) > 0;
    }

    @Override
    public String generatePlayerCertificateNumber() {
        String prefix = "BBP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return prefix + random;
    }

    @Override
    public void generatePlayerCertificate(Long id) {
        PlayerRegistration player = getById(id);
        if (player == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        if (player.getStatus() != PlayerRegistration.STATUS_APPROVED) {
            throw new BusinessException("只有审核通过的球员才能生成证书");
        }
        
        if (!StringUtils.hasText(player.getCertificateNumber())) {
            player.setCertificateNumber(generatePlayerCertificateNumber());
            updateById(player);
        }
    }

    @Override
    public void setCaptain(Long id) {
        PlayerRegistration player = getById(id);
        if (player == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        update(new LambdaQueryWrapper<PlayerRegistration>()
                .eq(PlayerRegistration::getTeamRegistrationId, player.getTeamRegistrationId())
                .eq(PlayerRegistration::getIsCaptain, 1)
                .set(PlayerRegistration::getIsCaptain, 0));
        
        player.setIsCaptain(1);
        updateById(player);
    }

    @Override
    public void unsetCaptain(Long id) {
        PlayerRegistration player = getById(id);
        if (player == null) {
            throw new BusinessException("球员报名记录不存在");
        }
        
        player.setIsCaptain(0);
        updateById(player);
    }

    private void updateTeamPlayerCount(Long teamRegistrationId) {
        int count = count(new LambdaQueryWrapper<PlayerRegistration>()
                .eq(PlayerRegistration::getTeamRegistrationId, teamRegistrationId)
                .eq(PlayerRegistration::getDeleted, 0));
        
        TeamRegistration teamRegistration = teamRegistrationMapper.selectById(teamRegistrationId);
        if (teamRegistration != null) {
            teamRegistration.setPlayerCount(count);
            teamRegistrationMapper.updateById(teamRegistration);
        }
    }
}
