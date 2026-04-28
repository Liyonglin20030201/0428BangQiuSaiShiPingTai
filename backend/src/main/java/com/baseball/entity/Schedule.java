package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("schedule")
public class Schedule extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long competitionId;
    
    private Long homeTeamId;
    
    private Long awayTeamId;
    
    private Long venueId;
    
    private LocalDate gameDate;
    
    private LocalTime startTime;
    
    private LocalTime endTime;
    
    private Integer gameStatus;
    
    private Integer roundNumber;
    
    private Long createBy;
}
