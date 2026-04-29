package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.VideoTacticalMarker;

import java.util.List;

public interface VideoTacticalMarkerService extends IService<VideoTacticalMarker> {
    
    Page<VideoTacticalMarker> getPage(Page<VideoTacticalMarker> page, Long videoId, Long clipId, Long userId);
    
    List<VideoTacticalMarker> getMarkersByVideo(Long videoId);
    
    List<VideoTacticalMarker> getMarkersByUser(Long userId, Long videoId);
    
    List<VideoTacticalMarker> getPublicMarkers(Long videoId);
    
    VideoTacticalMarker addMarker(VideoTacticalMarker marker, Long userId);
    
    void updateMarker(Long markerId, VideoTacticalMarker marker, Long userId);
    
    void deleteMarker(Long markerId, Long userId);
    
    void togglePublic(Long markerId, Long userId);
}
