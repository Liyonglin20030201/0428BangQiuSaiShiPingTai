package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RefereeAssignment;

import java.util.List;
import java.util.Map;

public interface RefereeAssignmentService extends IService<RefereeAssignment> {

    Page<RefereeAssignment> getPage(Page<RefereeAssignment> page, Long scheduleId, Long refereeId, Integer status);

    List<RefereeAssignment> getByScheduleId(Long scheduleId);

    List<RefereeAssignment> getByRefereeId(Long refereeId);

    RefereeAssignment assignReferee(Long scheduleId, Long refereeId, Integer roleType, Long assignBy);

    void batchAssignReferees(Long scheduleId, Map<Integer, Long> roleRefereeMap, Long assignBy);

    void confirmAssignment(Long id);

    void rejectAssignment(Long id, String reason);

    void cancelAssignment(Long id);

    void checkAndNotifyConflicts(Long scheduleId);

    Map<Long, Integer> getRefereeAssignmentCount(List<Long> refereeIds, String date);
}
