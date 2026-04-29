package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.RefereeInfo;

import java.util.List;
import java.util.Optional;

public interface RefereeInfoService extends IService<RefereeInfo> {

    Page<RefereeInfo> getPage(Page<RefereeInfo> page, Integer refereeLevel, Integer availabilityStatus);

    Optional<RefereeInfo> getByUserId(Long userId);

    List<RefereeInfo> getAvailableReferees();

    List<RefereeInfo> getRefereesByMinLevel(Integer minLevel);

    List<RefereeInfo> getTopReferees(Integer limit);

    RefereeInfo createOrUpdate(RefereeInfo refereeInfo);

    void updateAvailability(Long id, Integer status, String reason, String startDate, String endDate);

    void updateStats(Long refereeId);

    void updateRanking();

    boolean isAvailable(Long refereeId, String gameDate);

    int getRefereeLevelWeight(Integer level);
}
