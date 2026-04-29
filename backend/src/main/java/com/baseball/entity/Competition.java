package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("competition")
public class Competition extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long seasonId;
    
    private String competitionName;
    
    private String competitionType;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private String rules;
    
    private Integer status;
    
    private Long createBy;
}
