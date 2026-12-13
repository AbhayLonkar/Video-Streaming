
package com.abhay.videostreaming.repository;

import com.abhay.videostreaming.entity.Video;
import com.abhay.videostreaming.enums.VideoStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VideoRepository extends JpaRepository<Video, UUID> {

    Page<Video> findByStatusAndR2ObjectKeyIsNotNull(
            VideoStatus status,
            Pageable pageable);
}
