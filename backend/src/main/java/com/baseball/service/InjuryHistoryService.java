package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.InjuryHistory;

import java.util.List;

public interface InjuryHistoryService extends IService<InjuryHistory> {
    
    Page<InjuryHistory> getPage(Page<InjuryHistory> page, Long playerId, String bodyPart);
    
    List<InjuryHistory> getPlayerHistory(Long playerId);
    
    InjuryHistory createFromInjuryHistory(InjuryRecord injury);
    
    void transferToHistory(Long injuryRecordId);
    
    int getPlayerInjuryCount(Long playerId, String injuryType);
    
    List<InjuryHistory> getRecurrenceHistory(Long injuryId);
}
