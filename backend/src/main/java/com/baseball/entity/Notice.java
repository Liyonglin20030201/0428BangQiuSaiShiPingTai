package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notice")
public class Notice extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String title;
    
    private String content;
    
    private Integer noticeType;
    
    private String targetRole;
    
    private Integer isTop;
    
    private LocalDateTime publishTime;
    
    private Integer status;
    
    private Long createBy;
}
