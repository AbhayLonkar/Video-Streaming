
package com.abhay.videostreaming.controller;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.repository.VideoRepository;
import com.abhay.videostreaming.service.R2StorageService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/videos")
public class VideoStreamController {

    private final VideoRepository videoRepository;
    private final R2StorageService r2StorageService;

    public VideoStreamController(
            VideoRepository videoRepository,
            R2StorageService r2StorageService) {
        this.videoRepository = videoRepository;
        this.r2StorageService = r2StorageService;
    }

    @GetMapping("/{id}/stream")
    public Map<String, String> getStreamUrl(@PathVariable UUID id) {

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Video not found"));

        String streamUrl = r2StorageService.generatePresignedUrl(
                video.getR2ObjectKey());

        return Map.of("streamUrl", streamUrl);
    }
}
