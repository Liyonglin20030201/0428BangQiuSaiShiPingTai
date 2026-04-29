package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("injury_record")
public class InjuryRecord extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long playerId;
    
    private Long teamId;
    
    private String injuryType;
    
    private String bodyPart;
    
    private Integer severity;
    
    private LocalDate injuryDate;
    
    private Long gameId;
    
    private String injuryCause;
    
    private String initialDiagnosis;
    
    private LocalDate expectedRecoveryDate;
    
    private LocalDate actualRecoveryDate;
    
    private Integer currentStatus;
    
    private Integer availabilityStatus;
    
    private Integer daysOut;
    
    private Integer gamesMissed;
    
    private String doctorName;
    
    private String hospital;
    
    private Integer isChronic;
    
    private Integer recurrenceCount;
    
    private Long createBy;
}
