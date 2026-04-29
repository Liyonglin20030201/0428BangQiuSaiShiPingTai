package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("season")
public class Season extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String seasonName;
    
    private Integer seasonYear;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private Integer status;
    
    private String description;
    
    private Long createBy;
}
