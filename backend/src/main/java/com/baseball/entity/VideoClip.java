package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("video_clip")
public class VideoClip extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long videoId;
    
    private String clipTitle;
    
    private String clipDescription;
    
    private Integer startTime;
    
    private Integer endTime;
    
    private Integer duration;
    
    private Integer clipType;
    
    private String angleType;
    
    private String thumbnailUrl;
    
    private Integer viewCount;
    
    private Integer sortOrder;
}
