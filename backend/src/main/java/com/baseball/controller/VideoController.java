package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.entity.Video;
import com.baseball.entity.VideoClip;
import com.baseball.entity.VideoComment;
import com.baseball.entity.VideoTacticalMarker;
import com.baseball.security.LoginUser;
import com.baseball.service.VideoClipService;
import com.baseball.service.VideoCommentService;
import com.baseball.service.VideoService;
import com.baseball.service.VideoTacticalMarkerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {
    
    @Autowired
    private VideoService videoService;
    
    @Autowired
    private VideoClipService videoClipService;
    
    @Autowired
    private VideoCommentService videoCommentService;
    
    @Autowired
    private VideoTacticalMarkerService videoTacticalMarkerService;

    @GetMapping("/page")
    public Result<Page<Video>> getVideoPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer videoType,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(required = false) Integer status) {
        Page<Video> page = videoService.getPage(
                new Page<>(current, size), keyword, videoType, categoryId, scheduleId, status
        );
        return Result.success(page);
    }

    @GetMapping("/{videoId}")
    public Result<Video> getVideo(@PathVariable Long videoId) {
        Video video = videoService.getById(videoId);
        videoService.incrementViewCount(videoId);
        return Result.success(video);
    }

    @GetMapping("/featured")
    public Result<List<Video>> getFeaturedVideos(@RequestParam(defaultValue = "10") Integer limit) {
        List<Video> videos = videoService.getFeaturedVideos(limit);
        return Result.success(videos);
    }

    @GetMapping("/schedule/{scheduleId}")
    public Result<List<Video>> getVideosBySchedule(@PathVariable Long scheduleId) {
        List<Video> videos = videoService.getVideosBySchedule(scheduleId);
        return Result.success(videos);
    }

    @GetMapping("/team/{teamId}")
    public Result<List<Video>> getVideosByTeam(
            @PathVariable Long teamId,
            @RequestParam(defaultValue = "20") Integer limit) {
        List<Video> videos = videoService.getVideosByTeam(teamId, limit);
        return Result.success(videos);
    }

    @GetMapping("/player/{playerId}")
    public Result<List<Video>> getVideosByPlayer(
            @PathVariable Long playerId,
            @RequestParam(defaultValue = "20") Integer limit) {
        List<Video> videos = videoService.getVideosByPlayer(playerId, limit);
        return Result.success(videos);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Video> uploadVideo(
            @RequestBody Video video,
            @AuthenticationPrincipal LoginUser loginUser) {
        Video uploaded = videoService.uploadVideo(video, loginUser.getUser().getId());
        return Result.success("视频上传成功", uploaded);
    }

    @PutMapping("/{videoId}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> toggleFeatured(@PathVariable Long videoId) {
        videoService.toggleFeatured(videoId);
        return Result.success();
    }

    @PutMapping("/{videoId}/publish")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Void> publishVideo(@PathVariable Long videoId) {
        videoService.publishVideo(videoId);
        return Result.success();
    }

    @PutMapping("/{videoId}/unpublish")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Void> unpublishVideo(@PathVariable Long videoId) {
        videoService.unpublishVideo(videoId);
        return Result.success();
    }

    @DeleteMapping("/{videoId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteVideo(@PathVariable Long videoId) {
        videoService.deleteVideo(videoId);
        return Result.success();
    }

    @PostMapping("/{videoId}/like")
    public Result<Void> toggleLike(
            @PathVariable Long videoId,
            @AuthenticationPrincipal LoginUser loginUser) {
        videoService.toggleLike(videoId, loginUser.getUser().getId());
        return Result.success();
    }

    @GetMapping("/{videoId}/clips")
    public Result<List<VideoClip>> getVideoClips(@PathVariable Long videoId) {
        List<VideoClip> clips = videoClipService.getClipsByVideo(videoId);
        return Result.success(clips);
    }

    @PostMapping("/{videoId}/clips")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<VideoClip> addClip(
            @PathVariable Long videoId,
            @RequestBody VideoClip clip) {
        clip.setVideoId(videoId);
        VideoClip created = videoClipService.addClip(clip);
        return Result.success("片段添加成功", created);
    }

    @PostMapping("/clips/{clipId}/view")
    public Result<Void> incrementClipViewCount(@PathVariable Long clipId) {
        videoClipService.incrementClipViewCount(clipId);
        return Result.success();
    }

    @GetMapping("/{videoId}/comments")
    public Result<Page<VideoComment>> getVideoComments(
            @PathVariable Long videoId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<VideoComment> page = videoCommentService.getPage(
                new Page<>(current, size), videoId
        );
        return Result.success(page);
    }

    @PostMapping("/{videoId}/comments")
    public Result<VideoComment> addComment(
            @PathVariable Long videoId,
            @RequestBody VideoComment comment,
            @AuthenticationPrincipal LoginUser loginUser) {
        comment.setVideoId(videoId);
        VideoComment created = videoCommentService.addComment(comment, loginUser.getUser().getId());
        return Result.success("评论发布成功", created);
    }

    @DeleteMapping("/comments/{commentId}")
    public Result<Void> deleteComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal LoginUser loginUser) {
        videoCommentService.deleteComment(commentId, loginUser.getUser().getId());
        return Result.success();
    }

    @PostMapping("/comments/{commentId}/like")
    public Result<Void> likeComment(@PathVariable Long commentId) {
        videoCommentService.likeComment(commentId);
        return Result.success();
    }

    @PutMapping("/comments/{commentId}/top")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> toggleCommentTop(@PathVariable Long commentId) {
        videoCommentService.toggleTop(commentId);
        return Result.success();
    }

    @GetMapping("/{videoId}/markers")
    public Result<List<VideoTacticalMarker>> getVideoMarkers(@PathVariable Long videoId) {
        List<VideoTacticalMarker> markers = videoTacticalMarkerService.getMarkersByVideo(videoId);
        return Result.success(markers);
    }

    @GetMapping("/{videoId}/markers/public")
    public Result<List<VideoTacticalMarker>> getPublicMarkers(@PathVariable Long videoId) {
        List<VideoTacticalMarker> markers = videoTacticalMarkerService.getPublicMarkers(videoId);
        return Result.success(markers);
    }

    @GetMapping("/{videoId}/markers/my")
    public Result<List<VideoTacticalMarker>> getMyMarkers(
            @PathVariable Long videoId,
            @AuthenticationPrincipal LoginUser loginUser) {
        List<VideoTacticalMarker> markers = videoTacticalMarkerService.getMarkersByUser(
                loginUser.getUser().getId(), videoId
        );
        return Result.success(markers);
    }

    @PostMapping("/{videoId}/markers")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<VideoTacticalMarker> addMarker(
            @PathVariable Long videoId,
            @RequestBody VideoTacticalMarker marker,
            @AuthenticationPrincipal LoginUser loginUser) {
        marker.setVideoId(videoId);
        VideoTacticalMarker created = videoTacticalMarkerService.addMarker(
                marker, loginUser.getUser().getId()
        );
        return Result.success("标记添加成功", created);
    }

    @PutMapping("/markers/{markerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<VideoTacticalMarker> updateMarker(
            @PathVariable Long markerId,
            @RequestBody VideoTacticalMarker marker,
            @AuthenticationPrincipal LoginUser loginUser) {
        videoTacticalMarkerService.updateMarker(markerId, marker, loginUser.getUser().getId());
        return Result.success();
    }

    @DeleteMapping("/markers/{markerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> deleteMarker(
            @PathVariable Long markerId,
            @AuthenticationPrincipal LoginUser loginUser) {
        videoTacticalMarkerService.deleteMarker(markerId, loginUser.getUser().getId());
        return Result.success();
    }

    @PutMapping("/markers/{markerId}/public")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> toggleMarkerPublic(
            @PathVariable Long markerId,
            @AuthenticationPrincipal LoginUser loginUser) {
        videoTacticalMarkerService.togglePublic(markerId, loginUser.getUser().getId());
        return Result.success();
    }

    @GetMapping("/{videoId}/angles")
    public Result<List<Video>> getAngleVideos(@PathVariable Long videoId) {
        List<Video> angles = videoService.getAngleVideos(videoId);
        return Result.success(angles);
    }

    @GetMapping("/master/{masterVideoId}/angles")
    public Result<List<Video>> getAngleVideosByMaster(@PathVariable Long masterVideoId) {
        List<Video> angles = videoService.getAngleVideosByMaster(masterVideoId);
        return Result.success(angles);
    }

    @GetMapping("/{videoId}/with-angles")
    public Result<Map<String, List<Video>>> getVideoWithAngles(@PathVariable Long videoId) {
        Map<String, List<Video>> result = videoService.getVideoWithAngles(videoId);
        return Result.success(result);
    }

    @GetMapping("/angle-types")
    public Result<List<String>> getAvailableAngleTypes() {
        List<String> types = videoService.getAvailableAngleTypes();
        return Result.success(types);
    }

    @PostMapping("/master")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Video> createMasterVideo(
            @RequestBody Video video,
            @AuthenticationPrincipal LoginUser loginUser) {
        Video created = videoService.createMasterVideo(video, loginUser.getUser().getId());
        return Result.success("主视频创建成功", created);
    }

    @PostMapping("/master/{masterVideoId}/angles")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Video> addAngleVideo(
            @PathVariable Long masterVideoId,
            @RequestBody Video angleVideo,
            @AuthenticationPrincipal LoginUser loginUser) {
        Video created = videoService.addAngleVideo(angleVideo, masterVideoId);
        return Result.success("角度视频添加成功", created);
    }

    @PostMapping("/master/{masterVideoId}/associate")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Void> associateAngleVideos(
            @PathVariable Long masterVideoId,
            @RequestBody List<Long> angleVideoIds) {
        videoService.associateAngleVideos(masterVideoId, angleVideoIds);
        return Result.success();
    }

    @DeleteMapping("/angles/{angleVideoId}")
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public Result<Void> disassociateAngleVideo(@PathVariable Long angleVideoId) {
        videoService.disassociateAngleVideo(angleVideoId);
        return Result.success();
    }
}
