package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("video")
public class Video extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String videoTitle;
    
    private String videoDescription;
    
    private Integer videoType;
    
    private Long categoryId;
    
    private Long scheduleId;
    
    private Long seasonId;
    
    private Long competitionId;
    
    private Long teamId;
    
    private Long playerId;
    
    private Long masterVideoId;
    
    private String angleType;
    
    private String videoUrl;
    
    private String thumbnailUrl;
    
    private Integer duration;
    
    private String resolution;
    
    private Long fileSize;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer commentCount;
    
    private Integer shareCount;
    
    private Long uploadBy;
    
    private LocalDateTime uploadTime;
    
    private Integer status;
    
    private Integer isFeatured;
    
    private String tags;
}
