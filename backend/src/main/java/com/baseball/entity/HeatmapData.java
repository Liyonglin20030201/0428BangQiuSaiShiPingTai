package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("heatmap_data")
public class HeatmapData extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long seasonId;
    
    private Long gameId;
    
    private Long playerId;
    
    private Long teamId;
    
    private Integer heatmapType;
    
    private BigDecimal xCoordinate;
    
    private BigDecimal yCoordinate;
    
    private Integer zoneNumber;
    
    private Integer count;
    
    private String resultType;
}
