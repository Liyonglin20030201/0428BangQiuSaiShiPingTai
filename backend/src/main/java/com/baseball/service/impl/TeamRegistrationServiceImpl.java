package com.baseball.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baseball.entity.Player;
import com.baseball.entity.PlayerRegistration;
import com.baseball.entity.Team;
import com.baseball.entity.TeamRegistration;
import com.baseball.exception.BusinessException;
import com.baseball.mapper.PlayerRegistrationMapper;
import com.baseball.mapper.TeamRegistrationMapper;
import com.baseball.service.PlayerService;
import com.baseball.service.RegistrationAuditLogService;
import com.baseball.service.TeamRegistrationService;
import com.baseball.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class TeamRegistrationServiceImpl extends ServiceImpl<TeamRegistrationMapper, TeamRegistration> implements TeamRegistrationService {

    @Autowired
    private PlayerRegistrationMapper playerRegistrationMapper;

    @Autowired
    private TeamService teamService;

    @Autowired
    private PlayerService playerService;

    @Autowired
    private RegistrationAuditLogService auditLogService;

    @Override
    public Page<TeamRegistration> getPage(Page<TeamRegistration> page, Long seasonId, Integer status) {
        LambdaQueryWrapper<TeamRegistration> wrapper = new LambdaQueryWrapper<>();
        
        if (seasonId != null) {
            wrapper.eq(TeamRegistration::getSeasonId, seasonId);
        }
        
        if (status != null) {
            wrapper.eq(TeamRegistration::getStatus, status);
        }
        
        wrapper.orderByDesc(TeamRegistration::getCreateTime);
        
        return page(page, wrapper);
    }

    @Override
    public List<TeamRegistration> getBySeasonId(Long seasonId) {
        return list(new LambdaQueryWrapper<TeamRegistration>()
                .eq(TeamRegistration::getSeasonId, seasonId)
                .eq(TeamRegistration::getDeleted, 0)
                .orderByDesc(TeamRegistration::getSubmitTime));
    }

    @Override
    public List<TeamRegistration> getPendingList() {
        return list(new LambdaQueryWrapper<TeamRegistration>()
                .eq(TeamRegistration::getStatus, TeamRegistration.STATUS_PENDING)
                .eq(TeamRegistration::getDeleted, 0)
                .orderByAsc(TeamRegistration::getSubmitTime));
    }

    @Override
    public TeamRegistration submitApplication(TeamRegistration registration, Long userId) {
        if (registration.getId() != null) {
            TeamRegistration existing = getById(registration.getId());
            if (existing != null) {
                existing.setTeamName(registration.getTeamName());
                existing.setTeamLogo(registration.getTeamLogo());
                existing.setCity(registration.getCity());
                existing.setCoachName(registration.getCoachName());
                existing.setCoachPhone(registration.getCoachPhone());
                existing.setCoachEmail(registration.getCoachEmail());
                existing.setCoachId(registration.getCoachId());
                existing.setQualificationCertificates(registration.getQualificationCertificates());
                existing.setAttachmentUrls(registration.getAttachmentUrls());
                existing.setStoragePaths(registration.getStoragePaths());
                existing.setMinPlayers(registration.getMinPlayers());
                existing.setMaxPlayers(registration.getMaxPlayers());
                existing.setStatus(TeamRegistration.STATUS_PENDING);
                existing.setSubmitTime(LocalDateTime.now());
                
                updateById(existing);
                
                auditLogService.logTeamAction(existing.getId(), 
                        RegistrationAuditLogService.ACTION_SUBMIT, userId, "提交报名申请");
                
                return existing;
            }
        }
        
        registration.setStatus(TeamRegistration.STATUS_PENDING);
        registration.setSubmitTime(LocalDateTime.now());
        registration.setPlayerCount(0);
        if (registration.getMinPlayers() == null) {
            registration.setMinPlayers(15);
        }
        if (registration.getMaxPlayers() == null) {
            registration.setMaxPlayers(25);
        }
        
        save(registration);
        
        auditLogService.logTeamAction(registration.getId(), 
                RegistrationAuditLogService.ACTION_SUBMIT, userId, "提交报名申请");
        
        return registration;
    }

    @Override
    public TeamRegistration saveDraft(TeamRegistration registration, Long userId) {
        if (registration.getId() != null) {
            TeamRegistration existing = getById(registration.getId());
            if (existing != null) {
                existing.setTeamName(registration.getTeamName());
                existing.setTeamLogo(registration.getTeamLogo());
                existing.setCity(registration.getCity());
                existing.setCoachName(registration.getCoachName());
                existing.setCoachPhone(registration.getCoachPhone());
                existing.setCoachEmail(registration.getCoachEmail());
                existing.setCoachId(registration.getCoachId());
                existing.setQualificationCertificates(registration.getQualificationCertificates());
                existing.setAttachmentUrls(registration.getAttachmentUrls());
                existing.setStoragePaths(registration.getStoragePaths());
                existing.setMinPlayers(registration.getMinPlayers());
                existing.setMaxPlayers(registration.getMaxPlayers());
                existing.setStatus(TeamRegistration.STATUS_DRAFT);
                
                updateById(existing);
                
                return existing;
            }
        }
        
        registration.setStatus(TeamRegistration.STATUS_DRAFT);
        registration.setPlayerCount(0);
        if (registration.getMinPlayers() == null) {
            registration.setMinPlayers(15);
        }
        if (registration.getMaxPlayers() == null) {
            registration.setMaxPlayers(25);
        }
        
        save(registration);
        
        return registration;
    }

    @Override
    public void withdrawApplication(Long id) {
        TeamRegistration registration = getById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }
        
        if (registration.getStatus() != TeamRegistration.STATUS_PENDING) {
            throw new BusinessException("只有待审核状态的申请可以撤回");
        }
        
        registration.setStatus(TeamRegistration.STATUS_DRAFT);
        registration.setSubmitTime(null);
        updateById(registration);
        
        auditLogService.logTeamAction(id, RegistrationAuditLogService.ACTION_WITHDRAW, null, "撤回报名申请");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveApplication(Long id, Long reviewBy, String reviewComment) {
        TeamRegistration registration = getById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }
        
        if (registration.getStatus() != TeamRegistration.STATUS_PENDING) {
            throw new BusinessException("只有待审核状态的申请可以审核");
        }
        
        List<PlayerRegistration> players = playerRegistrationMapper.findByTeamRegistrationIdOrderByPlayerNumber(id);
        
        long approvedPlayers = players.stream()
                .filter(p -> p.getStatus() == PlayerRegistration.STATUS_APPROVED)
                .count();
        
        if (approvedPlayers < registration.getMinPlayers()) {
            throw new BusinessException("最少需要" + registration.getMinPlayers() + "名已审核通过的球员才能通过球队申请");
        }
        
        Team team = teamService.createFromRegistration(registration);
        
        for (PlayerRegistration player : players) {
            if (player.getStatus() == PlayerRegistration.STATUS_APPROVED) {
                try {
                    playerService.createFromRegistration(player, team.getId());
                } catch (Exception e) {
                    throw new BusinessException("创建球员失败: " + player.getPlayerName() + " - " + e.getMessage());
                }
            }
        }
        
        registration.setStatus(TeamRegistration.STATUS_APPROVED);
        registration.setTeamId(team.getId());
        registration.setReviewTime(LocalDateTime.now());
        registration.setReviewBy(reviewBy);
        registration.setReviewComment(reviewComment);
        
        if (!StringUtils.hasText(registration.getCertificateNumber())) {
            registration.setCertificateNumber(generateCertificateNumber());
        }
        
        updateById(registration);
        
        auditLogService.logTeamAction(id, RegistrationAuditLogService.ACTION_APPROVE, reviewBy, 
                reviewComment != null ? reviewComment : "审核通过");
    }

    @Override
    public void rejectApplication(Long id, Long reviewBy, String reviewComment) {
        TeamRegistration registration = getById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }
        
        if (registration.getStatus() != TeamRegistration.STATUS_PENDING) {
            throw new BusinessException("只有待审核状态的申请可以审核");
        }
        
        registration.setStatus(TeamRegistration.STATUS_REJECTED);
        registration.setReviewTime(LocalDateTime.now());
        registration.setReviewBy(reviewBy);
        registration.setReviewComment(reviewComment);
        
        updateById(registration);
        
        auditLogService.logTeamAction(id, RegistrationAuditLogService.ACTION_REJECT, reviewBy, 
                reviewComment != null ? reviewComment : "审核驳回");
    }

    @Override
    public void requestMoreInfo(Long id, Long reviewBy, String reviewComment) {
        TeamRegistration registration = getById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }
        
        if (registration.getStatus() != TeamRegistration.STATUS_PENDING) {
            throw new BusinessException("只有待审核状态的申请可以要求补充材料");
        }
        
        if (!StringUtils.hasText(reviewComment)) {
            throw new BusinessException("请说明需要补充的材料");
        }
        
        registration.setStatus(TeamRegistration.STATUS_NEED_MORE_INFO);
        registration.setReviewTime(LocalDateTime.now());
        registration.setReviewBy(reviewBy);
        registration.setReviewComment(reviewComment);
        
        updateById(registration);
        
        auditLogService.logTeamAction(id, RegistrationAuditLogService.ACTION_REQUEST_MORE, reviewBy, reviewComment);
    }

    @Override
    public void updatePlayerCount(Long teamRegistrationId) {
        int count = playerRegistrationMapper.countByTeamRegistrationId(teamRegistrationId);
        
        TeamRegistration registration = getById(teamRegistrationId);
        if (registration != null) {
            registration.setPlayerCount(count);
            updateById(registration);
        }
    }

    @Override
    public String generateCertificateNumber() {
        String prefix = "BB" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return prefix + random;
    }

    @Override
    public void generateCertificate(Long id) {
        TeamRegistration registration = getById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }
        
        if (registration.getStatus() != TeamRegistration.STATUS_APPROVED) {
            throw new BusinessException("只有审核通过的报名才能生成证书");
        }
        
        if (!StringUtils.hasText(registration.getCertificateNumber())) {
            registration.setCertificateNumber(generateCertificateNumber());
            updateById(registration);
        }
    }

    @Override
    public boolean canSubmit(Long seasonId) {
        return true;
    }

    @Override
    public boolean isTeamNameExists(Long seasonId, String teamName) {
        return count(new LambdaQueryWrapper<TeamRegistration>()
                .eq(TeamRegistration::getSeasonId, seasonId)
                .eq(TeamRegistration::getTeamName, teamName)
                .eq(TeamRegistration::getDeleted, 0)) > 0;
    }
}
