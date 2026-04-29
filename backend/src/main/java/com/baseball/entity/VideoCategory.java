package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("video_category")
public class VideoCategory extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String categoryName;
    
    private String categoryCode;
    
    private String description;
    
    private Long parentId;
    
    private Integer sortOrder;
}
