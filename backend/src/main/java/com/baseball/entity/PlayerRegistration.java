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
@TableName("player_registration")
public class PlayerRegistration implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long teamRegistrationId;

    private Long seasonId;

    private Long playerId;

    private String playerName;

    private Integer playerNumber;

    private String position;

    private String idCard;

    private String phone;

    private String email;

    private Long userId;

    private LocalDate birthDate;

    private Integer height;

    private Integer weight;

    private String idCardUrl;

    private String healthCertUrl;

    private String insuranceUrl;

    private String attachmentUrls;

    private String storagePaths;

    private Integer isCaptain;

    private Integer status;

    private String reviewComment;

    private String certificateNumber;

    private String certificateUrl;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int STATUS_DRAFT = 0;
    @TableField(exist = false)
    public static final int STATUS_PENDING = 1;
    @TableField(exist = false)
    public static final int STATUS_APPROVED = 2;
    @TableField(exist = false)
    public static final int STATUS_REJECTED = 3;
}
