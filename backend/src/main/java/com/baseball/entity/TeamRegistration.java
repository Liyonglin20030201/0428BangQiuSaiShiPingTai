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
@TableName("team_registration")
public class TeamRegistration implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long seasonId;

    private String teamName;

    private String teamLogo;

    private String city;

    private String coachName;

    private String coachPhone;

    private String coachEmail;

    private Long coachId;

    private String qualificationCertificates;

    private String attachmentUrls;

    private String storagePaths;

    private Integer playerCount;

    private Integer minPlayers;

    private Integer maxPlayers;

    private Long teamId;

    private Integer status;

    private LocalDateTime submitTime;

    private LocalDateTime reviewTime;

    private Long reviewBy;

    private String reviewComment;

    private LocalDateTime registrationDeadline;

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
    @TableField(exist = false)
    public static final int STATUS_NEED_MORE_INFO = 4;
}
