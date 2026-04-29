package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.RefereeEvaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface RefereeEvaluationMapper extends BaseMapper<RefereeEvaluation> {

    @Select("SELECT * FROM referee_evaluation WHERE referee_id = #{refereeId} AND deleted = 0 ORDER BY evaluate_time DESC")
    List<RefereeEvaluation> findByRefereeIdOrderByEvaluateTimeDesc(@Param("refereeId") Long refereeId);

    @Select("SELECT * FROM referee_evaluation WHERE schedule_id = #{scheduleId} AND deleted = 0")
    List<RefereeEvaluation> findByScheduleId(@Param("scheduleId") Long scheduleId);

    @Select("SELECT AVG(overall_score) FROM referee_evaluation WHERE referee_id = #{refereeId} AND deleted = 0")
    java.math.BigDecimal calculateAvgScoreByRefereeId(@Param("refereeId") Long refereeId);

    @Select("SELECT * FROM referee_evaluation WHERE schedule_id = #{scheduleId} AND referee_id = #{refereeId} AND evaluator_type = #{evaluatorType} AND deleted = 0")
    Optional<RefereeEvaluation> findByScheduleAndRefereeAndEvaluatorType(
            @Param("scheduleId") Long scheduleId,
            @Param("refereeId") Long refereeId,
            @Param("evaluatorType") Integer evaluatorType);
}
