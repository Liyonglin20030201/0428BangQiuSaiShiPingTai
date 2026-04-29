package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.Video;

import java.util.List;
import java.util.Map;

public interface VideoService extends IService<Video> {
    
    Page<Video> getPage(Page<Video> page, String keyword, Integer videoType, Long categoryId, Long scheduleId, Integer status);
    
    List<Video> getFeaturedVideos(Integer limit);
    
    List<Video> getVideosBySchedule(Long scheduleId);
    
    List<Video> getVideosByTeam(Long teamId, Integer limit);
    
    List<Video> getVideosByPlayer(Long playerId, Integer limit);
    
    Video uploadVideo(Video video, Long userId);
    
    void incrementViewCount(Long videoId);
    
    void toggleLike(Long videoId, Long userId);
    
    void toggleFeatured(Long videoId);
    
    void publishVideo(Long videoId);
    
    void unpublishVideo(Long videoId);
    
    void deleteVideo(Long videoId);
    
    List<Video> getAngleVideos(Long videoId);
    
    List<Video> getAngleVideosByMaster(Long masterVideoId);
    
    Video addAngleVideo(Video angleVideo, Long masterVideoId);
    
    void associateAngleVideos(Long masterVideoId, List<Long> angleVideoIds);
    
    void disassociateAngleVideo(Long angleVideoId);
    
    Map<String, List<Video>> getVideoWithAngles(Long videoId);
    
    List<String> getAvailableAngleTypes();
    
    Video createMasterVideo(Video video, Long userId);
}
