package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.TeamStats;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TeamStatsMapper extends BaseMapper<TeamStats> {
}
