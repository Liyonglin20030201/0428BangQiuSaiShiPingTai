package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("game_trend")
public class GameTrend extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long scheduleId;
    
    private Long seasonId;
    
    private Long competitionId;
    
    private LocalDate gameDate;
    
    private Long homeTeamId;
    
    private Long awayTeamId;
    
    private Integer homeScore;
    
    private Integer awayScore;
    
    private Integer homeHits;
    
    private Integer awayHits;
    
    private Integer homeErrors;
    
    private Integer awayErrors;
    
    private Long winningTeamId;
    
    private Long losingTeamId;
    
    private Integer isHomeWin;
    
    private Integer runDifference;
}
