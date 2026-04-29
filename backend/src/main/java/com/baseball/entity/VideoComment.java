package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("video_comment")
public class VideoComment extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long videoId;
    
    private Long userId;
    
    private Long parentId;
    
    private Long replyToUserId;
    
    private String content;
    
    private Integer likeCount;
    
    private Integer isTop;
    
    private Integer status;
}
