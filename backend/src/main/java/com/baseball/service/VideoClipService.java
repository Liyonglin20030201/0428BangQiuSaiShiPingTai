package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.VideoClip;

import java.util.List;

public interface VideoClipService extends IService<VideoClip> {
    
    Page<VideoClip> getPage(Page<VideoClip> page, Long videoId, Integer clipType);
    
    List<VideoClip> getClipsByVideo(Long videoId);
    
    List<VideoClip> getClipsByType(Long videoId, Integer clipType);
    
    VideoClip addClip(VideoClip clip);
    
    void incrementClipViewCount(Long clipId);
    
    void reorderClips(Long videoId, List<Long> clipIds);
}
