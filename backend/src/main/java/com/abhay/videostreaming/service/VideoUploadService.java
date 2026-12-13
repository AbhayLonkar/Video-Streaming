
package com.abhay.videostreaming.service;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.enums.VideoStatus;
import com.abhay.videostreaming.repository.VideoRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class VideoUploadService {

    private final R2StorageService r2StorageService;
    private final VideoRepository videoRepository;
    private final VideoMetadataService videoMetadataService;

    public VideoUploadService(
            R2StorageService r2StorageService,
            VideoRepository videoRepository,
            VideoMetadataService videoMetadataService) {

        this.r2StorageService = r2StorageService;
        this.videoRepository = videoRepository;
        this.videoMetadataService = videoMetadataService;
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

        Path tempFile = null;

        try {
            tempFile = r2StorageService.downloadToTempFile(objectKey);

            long duration = videoMetadataService.extractDuration(tempFile);

            Video video = new Video();
            video.setTitle(title);
            video.setDescription(description);
            video.setOriginalFilename(file.getOriginalFilename());
            video.setR2ObjectKey(objectKey);
            video.setDuration(duration);
            video.setStatus(VideoStatus.READY);

            return videoRepository.save(video);

        } catch (IOException | InterruptedException | RuntimeException exception) {

            r2StorageService.deleteVideo(objectKey);

            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            throw new IOException(
                    "Video upload or metadata extraction failed",
                    exception);

        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException exception) {
                    System.err.println(
                            "Could not delete temporary video: "
                                    + exception.getMessage());
                }
            }
        }
    }
}
