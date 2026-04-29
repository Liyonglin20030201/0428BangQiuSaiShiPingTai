package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.TeamRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TeamRegistrationMapper extends BaseMapper<TeamRegistration> {

    @Select("SELECT * FROM team_registration WHERE season_id = #{seasonId} AND deleted = 0 ORDER BY submit_time DESC")
    List<TeamRegistration> findBySeasonIdOrderBySubmitTimeDesc(@Param("seasonId") Long seasonId);

    @Select("SELECT * FROM team_registration WHERE status = #{status} AND deleted = 0 ORDER BY submit_time ASC")
    List<TeamRegistration> findByStatusOrderBySubmitTimeAsc(@Param("status") Integer status);

    @Select("SELECT * FROM team_registration WHERE season_id = #{seasonId} AND team_name = #{teamName} AND deleted = 0")
    Optional<TeamRegistration> findBySeasonIdAndTeamName(@Param("seasonId") Long seasonId, @Param("teamName") String teamName);

    @Update("UPDATE team_registration SET status = #{status}, review_time = NOW(), review_by = #{reviewBy}, review_comment = #{reviewComment} WHERE id = #{id}")
    int updateReviewStatus(@Param("id") Long id, @Param("status") Integer status, @Param("reviewBy") Long reviewBy, @Param("reviewComment") String reviewComment);
}
