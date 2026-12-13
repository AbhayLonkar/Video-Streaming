
package com.abhay.videostreaming.service;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.enums.VideoStatus;
import com.abhay.videostreaming.repository.VideoRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class VideoUploadService {

    private final R2StorageService r2StorageService;
    private final VideoRepository videoRepository;

    public VideoUploadService(
            R2StorageService r2StorageService,
            VideoRepository videoRepository) {
        this.r2StorageService = r2StorageService;
        this.videoRepository = videoRepository;
    }

    public Video uploadVideo(
            String title,
            String description,
            MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Video file is required");
        }

        if (file.getContentType() == null ||
                !file.getContentType().startsWith("video/")) {
            throw new IllegalArgumentException("Only video files are allowed");
        }

        String objectKey = r2StorageService.uploadVideo(file);

        try {
            Video video = new Video();
            video.setTitle(title);
            video.setDescription(description);
            video.setOriginalFilename(file.getOriginalFilename());
            video.setR2ObjectKey(objectKey);
            video.setStatus(VideoStatus.PROCESSING);

            return videoRepository.save(video);

        } catch (RuntimeException exception) {
            r2StorageService.deleteVideo(objectKey);
            throw exception;
        }
    }
}
