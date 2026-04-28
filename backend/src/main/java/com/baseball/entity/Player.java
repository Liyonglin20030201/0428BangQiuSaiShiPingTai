package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("player")
public class Player extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    
    private Long teamId;
    
    private Integer playerNumber;
    
    private String position;
    
    private BigDecimal battingAvg;
    
    private BigDecimal era;
    
    private Integer status;
}
