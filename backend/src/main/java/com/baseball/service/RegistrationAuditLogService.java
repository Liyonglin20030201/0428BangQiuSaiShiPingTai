package com.baseball.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RegistrationAuditLog;

import java.util.List;

public interface RegistrationAuditLogService extends IService<RegistrationAuditLog> {

    List<RegistrationAuditLog> getByTeamRegistration(Long teamRegistrationId);

    List<RegistrationAuditLog> getByPlayerRegistration(Long playerRegistrationId);

    void logTeamAction(Long teamRegistrationId, Integer action, Long auditBy, String auditComment);

    void logPlayerAction(Long playerRegistrationId, Integer action, Long auditBy, String auditComment);
}
