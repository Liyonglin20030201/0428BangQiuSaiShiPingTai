package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rehab_plan")
public class RehabPlan extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long injuryId;
    
    private Long playerId;
    
    private String planName;
    
    private String planDescription;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private LocalDate actualEndDate;
    
    private Integer currentPhase;
    
    private Integer totalPhases;
    
    private Integer status;
    
    private BigDecimal progressPercentage;
    
    private Long createBy;
    
    private String assignedTherapist;
}
