package com.abhay.videostreaming.repository;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.enums.VideoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VideoRepository extends JpaRepository<Video, UUID> {

    List<Video> findByStatusAndR2ObjectKeyIsNotNull(VideoStatus status);
}