package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.GameScore;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GameScoreMapper extends BaseMapper<GameScore> {
}
