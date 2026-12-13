package com.abhay.videostreaming.service;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.enums.VideoStatus;
import com.abhay.videostreaming.repository.VideoRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class VideoService {

    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public List<Video> getPublishedVideos() {
        return videoRepository.findByStatusAndR2ObjectKeyIsNotNull(
                VideoStatus.READY);
    }

    public Video getVideoById(UUID id) {
        return videoRepository.findById(id)
                .filter(video -> video.getStatus() == VideoStatus.READY)
                .orElseThrow(() -> new RuntimeException("Video not found: " + id));
    }

    public Video createVideo(Video video) {
        video.setId(null);
        video.setStatus(VideoStatus.READY);
        return videoRepository.save(video);
    }
}