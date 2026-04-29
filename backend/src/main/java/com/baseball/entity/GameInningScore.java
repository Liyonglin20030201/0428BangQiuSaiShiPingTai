package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("game_inning_score")
public class GameInningScore extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long gameScoreId;
    
    private Integer inningNumber;
    
    private Integer homeScore;
    
    private Integer awayScore;
}
