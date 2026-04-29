package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("team_stats")
public class TeamStats extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long teamId;
    
    private Long seasonId;
    
    private Integer gamesPlayed;
    
    private Integer wins;
    
    private Integer losses;
    
    private BigDecimal winRate;
    
    private Integer runsScored;
    
    private Integer runsAllowed;
    
    private Integer runDifference;
    
    private Integer hits;
    
    private Integer doubles;
    
    private Integer triples;
    
    private Integer homeRuns;
    
    private Integer stolenBases;
    
    private BigDecimal battingAvg;
    
    private BigDecimal era;
    
    private Integer currentStreak;
    
    private String last10Games;
    
    private Integer positionInStandings;
    
    private BigDecimal gamesBehind;
}
