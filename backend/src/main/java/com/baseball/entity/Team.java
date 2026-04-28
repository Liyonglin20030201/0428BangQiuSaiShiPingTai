package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("team")
public class Team extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String teamName;
    
    private String teamLogo;
    
    private String city;
    
    private Long coachId;
    
    private String description;
    
    private Integer status;
    
    private Long createBy;
}
