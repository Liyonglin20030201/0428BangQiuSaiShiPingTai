package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.MessageTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface MessageTemplateService extends IService<MessageTemplate> {

    Page<MessageTemplate> getPage(Page<MessageTemplate> page, Integer messageType, Integer channelType);

    List<MessageTemplate> getByMessageType(Integer messageType);

    Optional<MessageTemplate> getByCode(String templateCode);

    String renderTemplate(String templateCode, Map<String, Object> variables);

    String renderContent(String contentTemplate, Map<String, Object> variables);

    void enableTemplate(Long id);

    void disableTemplate(Long id);

    List<MessageTemplate> getEnabledTemplates();
}
