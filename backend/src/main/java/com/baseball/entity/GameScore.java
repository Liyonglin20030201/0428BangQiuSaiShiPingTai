package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("game_score")
public class GameScore extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long scheduleId;
    
    private Integer homeScore;
    
    private Integer awayScore;
    
    private Integer homeHits;
    
    private Integer awayHits;
    
    private Integer homeErrors;
    
    private Integer awayErrors;
    
    private String winningPitcher;
    
    private String losingPitcher;
    
    private String savePitcher;
    
    private Long umpireId;
    
    private LocalDateTime actualStartTime;
    
    private LocalDateTime actualEndTime;
    
    private String remark;
    
    private Long createBy;
}
