package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("video_like")
public class VideoLike extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long videoId;
    
    private Long userId;
    
    private LocalDateTime likeTime;
}
