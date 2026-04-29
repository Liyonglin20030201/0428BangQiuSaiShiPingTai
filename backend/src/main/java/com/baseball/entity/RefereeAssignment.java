package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("referee_assignment")
public class RefereeAssignment implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long scheduleId;

    private Long refereeId;

    private Integer roleType;

    private String roleName;

    private LocalDateTime assignTime;

    private Long assignBy;

    private Integer status;

    private LocalDateTime confirmTime;

    private String rejectReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int ROLE_HOME_PLATE = 0;
    @TableField(exist = false)
    public static final int ROLE_FIRST_BASE = 1;
    @TableField(exist = false)
    public static final int ROLE_SECOND_BASE = 2;
    @TableField(exist = false)
    public static final int ROLE_THIRD_BASE = 3;
    @TableField(exist = false)
    public static final int ROLE_LEFT_LINE = 4;
    @TableField(exist = false)
    public static final int ROLE_RIGHT_LINE = 5;
    @TableField(exist = false)
    public static final int ROLE_REPLAY = 6;

    @TableField(exist = false)
    public static final int STATUS_PENDING = 0;
    @TableField(exist = false)
    public static final int STATUS_CONFIRMED = 1;
    @TableField(exist = false)
    public static final int STATUS_REJECTED = 2;
    @TableField(exist = false)
    public static final int STATUS_CANCELLED = 3;
}
