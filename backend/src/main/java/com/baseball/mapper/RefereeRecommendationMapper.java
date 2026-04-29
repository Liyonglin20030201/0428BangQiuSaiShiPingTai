package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.RefereeRecommendation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RefereeRecommendationMapper extends BaseMapper<RefereeRecommendation> {

    @Select("SELECT * FROM referee_recommendation WHERE schedule_id = #{scheduleId} ORDER BY recommendation_score DESC")
    List<RefereeRecommendation> findByScheduleIdOrderByScoreDesc(@Param("scheduleId") Long scheduleId);

    @Select("SELECT * FROM referee_recommendation WHERE schedule_id = #{scheduleId} AND role_type = #{roleType} ORDER BY recommendation_score DESC")
    List<RefereeRecommendation> findByScheduleIdAndRoleTypeOrderByScoreDesc(
            @Param("scheduleId") Long scheduleId,
            @Param("roleType") Integer roleType);
}
