package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("video_tactical_marker")
public class VideoTacticalMarker extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long videoId;
    
    private Long clipId;
    
    private Long userId;
    
    private String markerName;
    
    private String markerType;
    
    private Integer timestampStart;
    
    private Integer timestampEnd;
    
    private BigDecimal xCoordinate;
    
    private BigDecimal yCoordinate;
    
    private String drawingData;
    
    private String notes;
    
    private Integer isPublic;
}
