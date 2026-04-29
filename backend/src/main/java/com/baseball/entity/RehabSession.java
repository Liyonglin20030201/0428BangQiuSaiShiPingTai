package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rehab_session")
public class RehabSession extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long rehabPlanId;
    
    private Long playerId;
    
    private LocalDate sessionDate;
    
    private Integer sessionPhase;
    
    private String sessionType;
    
    private String exercises;
    
    private Integer durationMinutes;
    
    private Integer painLevel;
    
    private Integer performanceRating;
    
    private String notes;
    
    private String therapistName;
    
    private Integer isCompleted;
}
