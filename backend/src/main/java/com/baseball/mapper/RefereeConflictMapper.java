package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.RefereeConflict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RefereeConflictMapper extends BaseMapper<RefereeConflict> {

    @Select("SELECT * FROM referee_conflict WHERE referee_id = #{refereeId} AND deleted = 0 ORDER BY conflict_level DESC")
    List<RefereeConflict> findByRefereeIdOrderByConflictLevelDesc(@Param("refereeId") Long refereeId);

    @Select("SELECT * FROM referee_conflict WHERE is_resolved = 0 AND deleted = 0 ORDER BY conflict_level DESC")
    List<RefereeConflict> findUnresolvedOrderByConflictLevelDesc();
}
