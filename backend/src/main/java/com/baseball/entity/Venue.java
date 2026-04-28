package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("venue")
public class Venue extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String venueName;
    
    private String address;
    
    private Integer capacity;
    
    private Integer status;
}
