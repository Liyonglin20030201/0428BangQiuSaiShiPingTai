package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.VideoComment;

import java.util.List;

public interface VideoCommentService extends IService<VideoComment> {
    
    Page<VideoComment> getPage(Page<VideoComment> page, Long videoId);
    
    List<VideoComment> getCommentsByVideo(Long videoId);
    
    List<VideoComment> getRepliesByParent(Long parentId);
    
    VideoComment addComment(VideoComment comment, Long userId);
    
    void deleteComment(Long commentId, Long userId);
    
    void likeComment(Long commentId);
    
    void toggleTop(Long commentId);
}
