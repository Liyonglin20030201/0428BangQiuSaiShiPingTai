package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("injury_history")
public class InjuryHistory extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long playerId;
    
    private String injuryType;
    
    private String bodyPart;
    
    private LocalDate injuryDate;
    
    private LocalDate recoveryDate;
    
    private Integer severity;
    
    private Integer gamesMissed;
    
    private Integer daysOut;
    
    private Integer isRecurrence;
    
    private Long relatedInjuryId;
    
    private String treatmentSummary;
}
