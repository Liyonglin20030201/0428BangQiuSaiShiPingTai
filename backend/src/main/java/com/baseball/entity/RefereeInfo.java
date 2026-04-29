package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("referee_info")
public class RefereeInfo implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer refereeLevel;

    private String licenseNumber;

    private LocalDate licenseIssueDate;

    private LocalDate licenseExpireDate;

    private String specialty;

    private Integer availabilityStatus;

    private String unavailableReason;

    private LocalDate unavailableStart;

    private LocalDate unavailableEnd;

    private Integer totalGames;

    private Integer thisSeasonGames;

    private java.math.BigDecimal avgScore;

    private Integer ranking;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int LEVEL_JUNIOR = 1;
    @TableField(exist = false)
    public static final int LEVEL_INTERMEDIATE = 2;
    @TableField(exist = false)
    public static final int LEVEL_SENIOR = 3;
    @TableField(exist = false)
    public static final int LEVEL_NATIONAL = 4;
    @TableField(exist = false)
    public static final int LEVEL_INTERNATIONAL = 5;

    @TableField(exist = false)
    public static final int AVAILABLE = 1;
    @TableField(exist = false)
    public static final int UNAVAILABLE = 0;
    @TableField(exist = false)
    public static final int ON_LEAVE = 2;
}
