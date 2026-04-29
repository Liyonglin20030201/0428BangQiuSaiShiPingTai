package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.PlayerStats;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlayerStatsMapper extends BaseMapper<PlayerStats> {
}
