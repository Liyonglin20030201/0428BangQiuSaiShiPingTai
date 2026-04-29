package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.InjuryRecord;

import java.util.List;

public interface InjuryRecordService extends IService<InjuryRecord> {
    
    Page<InjuryRecord> getPage(Page<InjuryRecord> page, Long teamId, Long playerId, Integer currentStatus, Integer severity);
    
    List<InjuryRecord> getPlayerActiveInjuries(Long playerId);
    
    List<InjuryRecord> getTeamInjuredPlayers(Long teamId);
    
    InjuryRecord createInjury(InjuryRecord injury, Long userId);
    
    void updateInjuryStatus(Long injuryId, Integer currentStatus);
    
    void markAsRecovered(Long injuryId);
    
    void updateAvailabilityStatus(Long playerId);
    
    boolean isPlayerAvailable(Long playerId);
    
    List<InjuryRecord> getPlayerInjuryHistory(Long playerId);
}
