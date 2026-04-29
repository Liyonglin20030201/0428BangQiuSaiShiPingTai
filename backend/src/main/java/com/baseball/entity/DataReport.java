package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_report")
public class DataReport extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String reportName;
    
    private Integer reportType;
    
    private Long targetId;
    
    private Long seasonId;
    
    private String reportParams;
    
    private String reportData;
    
    private LocalDateTime generateTime;
    
    private Long generateBy;
    
    private Integer status;
    
    private String filePath;
}
