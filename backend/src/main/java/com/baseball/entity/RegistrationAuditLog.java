package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("registration_audit_log")
public class RegistrationAuditLog implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Integer registrationType;

    private Long registrationId;

    private Integer action;

    private Long auditBy;

    private String auditComment;

    private LocalDateTime createTime;

    @TableField(exist = false)
    public static final int TYPE_TEAM = 0;
    @TableField(exist = false)
    public static final int TYPE_PLAYER = 1;

    @TableField(exist = false)
    public static final int ACTION_SUBMIT = 0;
    @TableField(exist = false)
    public static final int ACTION_APPROVE = 1;
    @TableField(exist = false)
    public static final int ACTION_REJECT = 2;
    @TableField(exist = false)
    public static final int ACTION_REQUEST_MORE = 3;
    @TableField(exist = false)
    public static final int ACTION_WITHDRAW = 4;
}
