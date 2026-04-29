package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.RegistrationAuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RegistrationAuditLogMapper extends BaseMapper<RegistrationAuditLog> {

    @Select("SELECT * FROM registration_audit_log WHERE registration_type = #{registrationType} AND registration_id = #{registrationId} ORDER BY create_time DESC")
    List<RegistrationAuditLog> findByRegistrationOrderByCreateTimeDesc(
            @Param("registrationType") Integer registrationType,
            @Param("registrationId") Long registrationId);
}
