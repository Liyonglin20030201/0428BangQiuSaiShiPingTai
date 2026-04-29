package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.MessageSendRecord;

import java.util.List;

public interface MessageSendRecordService extends IService<MessageSendRecord> {

    Page<MessageSendRecord> getPage(Page<MessageSendRecord> page, Long userId, Integer channelType, Integer sendStatus);

    List<MessageSendRecord> getPendingRecords();

    List<MessageSendRecord> getFailedRecords();

    void updateSendStatus(Long id, Integer status, String failReason);

    void retrySend(Long id);

    void retryFailedRecords();
}
