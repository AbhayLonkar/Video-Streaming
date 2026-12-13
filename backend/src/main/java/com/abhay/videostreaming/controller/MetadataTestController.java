
package com.abhay.videostreaming.controller;

import com.abhay.videostreaming.dto.MediaMetadata;
import com.abhay.videostreaming.service.VideoMetadataService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/test")
public class MetadataTestController {

    private final VideoMetadataService metadataService;

    public MetadataTestController(VideoMetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @PostMapping(value = "/metadata", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MediaMetadata extractMetadata(
            @RequestParam("file") MultipartFile file) throws Exception {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        String filename = file.getOriginalFilename();

        String extension = ".tmp";

        if (filename != null && filename.contains(".")) {
            extension = filename.substring(filename.lastIndexOf("."));
        }

        Path tempFile = Files.createTempFile("metadata-test-", extension);

        try {
            file.transferTo(tempFile);

            return metadataService.extractMetadata(tempFile);

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
