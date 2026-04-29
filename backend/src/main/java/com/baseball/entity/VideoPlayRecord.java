package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("video_play_record")
public class VideoPlayRecord extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long videoId;
    
    private Long userId;
    
    private LocalDateTime playTime;
    
    private Integer watchDuration;
    
    private Integer lastPosition;
    
    private Integer isCompleted;
    
    private String deviceType;
    
    private String ipAddress;
}
