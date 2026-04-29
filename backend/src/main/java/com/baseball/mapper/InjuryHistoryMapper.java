package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.InjuryHistory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InjuryHistoryMapper extends BaseMapper<InjuryHistory> {
}
