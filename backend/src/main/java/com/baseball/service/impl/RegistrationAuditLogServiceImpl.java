package com.baseball.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baseball.entity.RegistrationAuditLog;
import com.baseball.mapper.RegistrationAuditLogMapper;
import com.baseball.service.RegistrationAuditLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistrationAuditLogServiceImpl extends ServiceImpl<RegistrationAuditLogMapper, RegistrationAuditLog> implements RegistrationAuditLogService {

    public static final int ACTION_SUBMIT = 0;
    public static final int ACTION_APPROVE = 1;
    public static final int ACTION_REJECT = 2;
    public static final int ACTION_REQUEST_MORE = 3;
    public static final int ACTION_WITHDRAW = 4;

    @Override
    public List<RegistrationAuditLog> getByTeamRegistration(Long teamRegistrationId) {
        return list(new LambdaQueryWrapper<RegistrationAuditLog>()
                .eq(RegistrationAuditLog::getRegistrationType, 0)
                .eq(RegistrationAuditLog::getRegistrationId, teamRegistrationId)
                .orderByDesc(RegistrationAuditLog::getCreateTime));
    }

    @Override
    public List<RegistrationAuditLog> getByPlayerRegistration(Long playerRegistrationId) {
        return list(new LambdaQueryWrapper<RegistrationAuditLog>()
                .eq(RegistrationAuditLog::getRegistrationType, 1)
                .eq(RegistrationAuditLog::getRegistrationId, playerRegistrationId)
                .orderByDesc(RegistrationAuditLog::getCreateTime));
    }

    @Override
    public void logTeamAction(Long teamRegistrationId, Integer action, Long auditBy, String auditComment) {
        RegistrationAuditLog log = new RegistrationAuditLog();
        log.setRegistrationType(0);
        log.setRegistrationId(teamRegistrationId);
        log.setAction(action);
        log.setAuditBy(auditBy);
        log.setAuditComment(auditComment);
        log.setCreateTime(LocalDateTime.now());
        
        save(log);
    }

    @Override
    public void logPlayerAction(Long playerRegistrationId, Integer action, Long auditBy, String auditComment) {
        RegistrationAuditLog log = new RegistrationAuditLog();
        log.setRegistrationType(1);
        log.setRegistrationId(playerRegistrationId);
        log.setAction(action);
        log.setAuditBy(auditBy);
        log.setAuditComment(auditComment);
        log.setCreateTime(LocalDateTime.now());
        
        save(log);
    }
}
