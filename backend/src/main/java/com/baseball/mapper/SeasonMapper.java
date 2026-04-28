package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.Season;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SeasonMapper extends BaseMapper<Season> {
}
