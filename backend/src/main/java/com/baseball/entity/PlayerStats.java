package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("player_stats")
public class PlayerStats extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long playerId;
    
    private Long teamId;
    
    private Long seasonId;
    
    private Integer gamesPlayed;
    
    private Integer plateAppearances;
    
    private Integer atBats;
    
    private Integer hits;
    
    private Integer doubles;
    
    private Integer triples;
    
    private Integer homeRuns;
    
    private Integer runsBattedIn;
    
    private Integer runs;
    
    private Integer stolenBases;
    
    private Integer caughtStealing;
    
    private Integer basesOnBalls;
    
    private Integer strikeouts;
    
    private BigDecimal battingAvg;
    
    private BigDecimal onBasePct;
    
    private BigDecimal sluggingPct;
    
    private BigDecimal ops;
    
    private BigDecimal inningsPitched;
    
    private Integer hitsAllowed;
    
    private Integer runsAllowed;
    
    private Integer earnedRuns;
    
    private Integer homeRunsAllowed;
    
    private Integer basesOnBallsPitched;
    
    private Integer strikeoutsPitched;
    
    private BigDecimal era;
    
    private BigDecimal whip;
    
    private Integer wins;
    
    private Integer losses;
    
    private Integer saves;
    
    private Integer statType;
}
