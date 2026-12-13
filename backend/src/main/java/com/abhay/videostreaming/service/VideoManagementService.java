
package com.abhay.videostreaming.service;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.repository.VideoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class VideoManagementService {

    private final VideoRepository videoRepository;
    private final R2StorageService r2StorageService;

    public VideoManagementService(
            VideoRepository videoRepository,
            R2StorageService r2StorageService) {
        this.videoRepository = videoRepository;
        this.r2StorageService = r2StorageService;
    }

    @Transactional
    public void deleteVideo(UUID id) {

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        String objectKey = video.getR2ObjectKey();

        // Delete the actual file from Cloudflare R2 first
        if (objectKey != null && !objectKey.isBlank()) {
            r2StorageService.deleteVideo(objectKey);
        }

        // Delete the database record
        videoRepository.delete(video);
    }

    @Transactional
    public Video updateVideo(
            UUID id,
            String title,
            String description) {

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }

        video.setTitle(title);
        video.setDescription(description);

        return videoRepository.save(video);
    }

}
