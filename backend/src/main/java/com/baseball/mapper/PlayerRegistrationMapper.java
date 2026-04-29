package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.PlayerRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PlayerRegistrationMapper extends BaseMapper<PlayerRegistration> {

    @Select("SELECT * FROM player_registration WHERE team_registration_id = #{teamRegistrationId} AND deleted = 0 ORDER BY player_number ASC")
    List<PlayerRegistration> findByTeamRegistrationIdOrderByPlayerNumber(@Param("teamRegistrationId") Long teamRegistrationId);

    @Select("SELECT * FROM player_registration WHERE season_id = #{seasonId} AND player_id = #{playerId} AND deleted = 0")
    Optional<PlayerRegistration> findBySeasonIdAndPlayerId(@Param("seasonId") Long seasonId, @Param("playerId") Long playerId);

    @Select("SELECT COUNT(*) FROM player_registration WHERE team_registration_id = #{teamRegistrationId} AND deleted = 0")
    int countByTeamRegistrationId(@Param("teamRegistrationId") Long teamRegistrationId);

    @Update("UPDATE player_registration SET status = #{status}, review_comment = #{reviewComment} WHERE id = #{id}")
    int updateReviewStatus(@Param("id") Long id, @Param("status") Integer status, @Param("reviewComment") String reviewComment);
}
