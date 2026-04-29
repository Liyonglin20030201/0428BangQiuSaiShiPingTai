package com.baseball.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RefereeConflict;

import java.util.List;

public interface RefereeConflictService extends IService<RefereeConflict> {

    List<RefereeConflict> getByRefereeId(Long refereeId);

    List<RefereeConflict> getUnresolvedConflicts();

    RefereeConflict detectAndCreateConflict(Long refereeId, Long scheduleId1, Long scheduleId2,
                                              Integer conflictType, Integer conflictLevel);

    List<RefereeConflict> detectConflictsForReferee(Long refereeId);

    void resolveConflict(Long id, String resolveMethod);

    boolean hasTimeConflict(Long refereeId, String gameDate, String startTime, String endTime);

    boolean hasFatigueConflict(Long refereeId, String gameDate);

    boolean hasConflictOfInterest(Long refereeId, Long homeTeamId, Long awayTeamId);
}
