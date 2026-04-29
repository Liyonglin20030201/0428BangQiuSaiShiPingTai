package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.MessageSendRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MessageSendRecordMapper extends BaseMapper<MessageSendRecord> {

    @Select("SELECT * FROM message_send_record WHERE user_id = #{userId} AND deleted = 0 ORDER BY create_time DESC")
    List<MessageSendRecord> findByUserIdOrderByCreateTimeDesc(@Param("userId") Long userId);

    @Select("SELECT * FROM message_send_record WHERE send_status = #{status} AND deleted = 0 ORDER BY create_time ASC")
    List<MessageSendRecord> findBySendStatusOrderByCreateTimeAsc(@Param("status") Integer status);
}
