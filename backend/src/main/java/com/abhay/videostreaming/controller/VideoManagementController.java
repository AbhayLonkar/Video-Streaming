
package com.abhay.videostreaming.controller;

import com.abhay.videostreaming.service.VideoManagementService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.abhay.videostreaming.entity.Video;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/videos")
public class VideoManagementController {

    private final VideoManagementService videoManagementService;

    public VideoManagementController(
            VideoManagementService videoManagementService) {
        this.videoManagementService = videoManagementService;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteVideo(
            @PathVariable UUID id) {

        videoManagementService.deleteVideo(id);

        return ResponseEntity.ok(
                Map.of("message", "Video deleted successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Video> updateVideo(
            @PathVariable UUID id,
            @RequestBody Map<String, String> request) {

        try {
            Video updatedVideo = videoManagementService.updateVideo(
                    id,
                    request.get("title"),
                    request.get("description"));

            return ResponseEntity.ok(updatedVideo);

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage());
        }
    }

}
