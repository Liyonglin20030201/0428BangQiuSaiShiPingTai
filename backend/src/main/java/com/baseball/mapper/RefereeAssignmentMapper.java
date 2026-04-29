package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.RefereeAssignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface RefereeAssignmentMapper extends BaseMapper<RefereeAssignment> {

    @Select("SELECT * FROM referee_assignment WHERE schedule_id = #{scheduleId} AND deleted = 0")
    List<RefereeAssignment> findByScheduleId(@Param("scheduleId") Long scheduleId);

    @Select("SELECT * FROM referee_assignment WHERE referee_id = #{refereeId} AND deleted = 0 ORDER BY assign_time DESC")
    List<RefereeAssignment> findByRefereeIdOrderByAssignTimeDesc(@Param("refereeId") Long refereeId);

    @Select("SELECT * FROM referee_assignment WHERE schedule_id = #{scheduleId} AND role_type = #{roleType} AND deleted = 0")
    Optional<RefereeAssignment> findByScheduleIdAndRoleType(@Param("scheduleId") Long scheduleId, @Param("roleType") Integer roleType);

    @Select("SELECT * FROM referee_assignment WHERE referee_id = #{refereeId} AND status IN (0,1) AND deleted = 0")
    List<RefereeAssignment> findActiveByRefereeId(@Param("refereeId") Long refereeId);
}
