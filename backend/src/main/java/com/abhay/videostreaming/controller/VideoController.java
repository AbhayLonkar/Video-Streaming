
package com.abhay.videostreaming.controller;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.service.VideoService;
import com.abhay.videostreaming.service.R2StorageService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class VideoController {

    private final VideoService videoService;
    private final R2StorageService r2StorageService;

    public VideoController(
            VideoService videoService,
            R2StorageService r2StorageService) {
        this.videoService = videoService;
        this.r2StorageService = r2StorageService;
    }

    @GetMapping("/videos")
    public Page<Video> getPublishedVideos(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return videoService.getPublishedVideos(pageable);
    }

    @GetMapping("/videos/{id}")
    public Video getVideoById(@PathVariable UUID id) {
        return videoService.getVideoById(id);
    }

    @GetMapping("/videos/{id}/playback")
    public Map<String, Object> getPlaybackUrl(@PathVariable UUID id) {

        Video video = videoService.getVideoById(id);

        if (video.getR2ObjectKey() == null ||
                video.getR2ObjectKey().isBlank()) {
            throw new IllegalStateException(
                    "Video file is not available for playback");
        }

        String playbackUrl = r2StorageService.generatePresignedUrl(
                video.getR2ObjectKey());

        return Map.of(
                "playbackUrl", playbackUrl,
                "expiresInSeconds", 1800);
    }

    @PostMapping("/admin/videos")
    @ResponseStatus(HttpStatus.CREATED)
    public Video createVideo(@RequestBody Video video) {
        return videoService.createVideo(video);
    }
}
