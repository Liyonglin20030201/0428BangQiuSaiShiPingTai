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
@TableName("referee_conflict")
public class RefereeConflict implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long refereeId;

    private Long scheduleId1;

    private Long scheduleId2;

    private Integer conflictType;

    private Integer conflictLevel;

    private Integer isResolved;

    private String resolveMethod;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int TYPE_TIME_OVERLAP = 0;
    @TableField(exist = false)
    public static final int TYPE_FATIGUE = 1;
    @TableField(exist = false)
    public static final int TYPE_CONFLICT_OF_INTEREST = 2;

    @TableField(exist = false)
    public static final int LEVEL_LOW = 1;
    @TableField(exist = false)
    public static final int LEVEL_MEDIUM = 2;
    @TableField(exist = false)
    public static final int LEVEL_HIGH = 3;
}
