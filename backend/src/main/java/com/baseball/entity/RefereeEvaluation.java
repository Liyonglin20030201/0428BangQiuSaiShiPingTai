package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("referee_evaluation")
public class RefereeEvaluation implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long scheduleId;

    private Long refereeId;

    private Long assignmentId;

    private Integer evaluatorType;

    private Long evaluatorId;

    private java.math.BigDecimal overallScore;

    private java.math.BigDecimal accuracyScore;

    private java.math.BigDecimal positioningScore;

    private java.math.BigDecimal communicationScore;

    private java.math.BigDecimal ruleMasteryScore;

    private Integer keyCallAccuracy;

    private Integer keyCallTotal;

    private Integer controversialCalls;

    private String comment;

    private Integer isKeyGame;

    private LocalDateTime evaluateTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int EVALUATOR_TECHNICAL_DELEGATE = 0;
    @TableField(exist = false)
    public static final int EVALUATOR_HOME_COACH = 1;
    @TableField(exist = false)
    public static final int EVALUATOR_AWAY_COACH = 2;
    @TableField(exist = false)
    public static final int EVALUATOR_SYSTEM = 3;
}
