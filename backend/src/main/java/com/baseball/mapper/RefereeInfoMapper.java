package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.RefereeInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface RefereeInfoMapper extends BaseMapper<RefereeInfo> {

    @Select("SELECT * FROM referee_info WHERE user_id = #{userId} AND deleted = 0")
    Optional<RefereeInfo> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM referee_info WHERE availability_status = #{availabilityStatus} AND deleted = 0 ORDER BY avg_score DESC")
    List<RefereeInfo> findByAvailabilityStatusOrderByAvgScoreDesc(@Param("availabilityStatus") Integer availabilityStatus);

    @Select("SELECT * FROM referee_info WHERE referee_level >= #{minLevel} AND deleted = 0 ORDER BY avg_score DESC")
    List<RefereeInfo> findByMinLevelOrderByAvgScoreDesc(@Param("minLevel") Integer minLevel);

    @Select("SELECT * FROM referee_info WHERE deleted = 0 ORDER BY avg_score DESC")
    List<RefereeInfo> findAllOrderByAvgScoreDesc();
}
