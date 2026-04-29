package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Select("SELECT COUNT(*) FROM message WHERE user_id = #{userId} AND is_read = 0 AND deleted = 0")
    int countUnreadByUserId(@Param("userId") Long userId);

    @Update("UPDATE message SET is_read = 1, read_time = NOW() WHERE id = #{id}")
    int markAsRead(@Param("id") Long id);

    @Update("UPDATE message SET is_read = 1, read_time = NOW() WHERE user_id = #{userId} AND is_read = 0")
    int markAllAsRead(@Param("userId") Long userId);

    @Select("SELECT * FROM message WHERE user_id = #{userId} AND deleted = 0 ORDER BY send_time DESC")
    List<Message> findByUserIdOrderBySendTimeDesc(@Param("userId") Long userId);

    @Select("SELECT * FROM message WHERE related_type = #{relatedType} AND related_id = #{relatedId} AND deleted = 0")
    List<Message> findByRelated(@Param("relatedType") Integer relatedType, @Param("relatedId") Long relatedId);
}
