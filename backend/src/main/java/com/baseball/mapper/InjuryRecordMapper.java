package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.InjuryRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InjuryRecordMapper extends BaseMapper<InjuryRecord> {
}
