
package com.abhay.videostreaming.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.time.Duration;

import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.util.Locale;
import software.amazon.awssdk.core.sync.RequestBody;

import java.nio.file.Files;
import java.nio.file.Path;

import java.io.IOException;
import java.util.UUID;

@Service
public class R2StorageService {

        private final S3Client s3Client;
        private final S3Presigner s3Presigner;

        @Value("${app.r2.bucket}")
        private String bucketName;

        public R2StorageService(
                        S3Client s3Client,
                        S3Presigner s3Presigner) {
                this.s3Client = s3Client;
                this.s3Presigner = s3Presigner;
        }

        public String uploadVideo(MultipartFile file) throws IOException {

                String originalFilename = file.getOriginalFilename();

                String extension = "";

                if (originalFilename != null &&
                                originalFilename.contains(".")) {
                        extension = originalFilename.substring(
                                        originalFilename.lastIndexOf("."));
                }

                String objectKey = "originals/"
                                + UUID.randomUUID()
                                + extension;

                PutObjectRequest request = PutObjectRequest.builder()
                                .bucket(bucketName)
                                .key(objectKey)
                                .contentType(file.getContentType())
                                .contentLength(file.getSize())
                                .build();

                s3Client.putObject(
                                request,
                                RequestBody.fromInputStream(
                                                file.getInputStream(),
                                                file.getSize()));

                return objectKey;
        }

        public void uploadFile(Path file, String objectKey) throws IOException {
                if (file == null || !Files.isRegularFile(file)) {
                        throw new IOException("File does not exist: " + file);
                }

                String filename = file.getFileName().toString().toLowerCase(Locale.ROOT);

                String contentType = switch (filename.substring(filename.lastIndexOf('.') + 1)) {
                        case "m3u8" -> "application/vnd.apple.mpegurl";
                        case "ts" -> "video/mp2t";
                        case "m4s" -> "video/iso.segment";
                        case "vtt" -> "text/vtt";
                        case "m4a" -> "audio/mp4";
                        case "mp4" -> "video/mp4";
                        default -> "application/octet-stream";
                };

                PutObjectRequest request = PutObjectRequest.builder()
                                .bucket(bucketName)
                                .key(objectKey)
                                .contentType(contentType)
                                .contentLength(Files.size(file))
                                .build();

                s3Client.putObject(request, RequestBody.fromFile(file));
        }

        public void deleteVideo(String objectKey) {

                s3Client.deleteObject(builder -> builder
                                .bucket(bucketName)
                                .key(objectKey));
        }

        public String generatePresignedUrl(String objectKey) {

                GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                                .bucket(bucketName)
                                .key(objectKey)
                                .build();

                GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                                .signatureDuration(Duration.ofMinutes(30))
                                .getObjectRequest(getObjectRequest)
                                .build();

                PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);

                return presignedRequest.url().toString();
        }

        public Path downloadToTempFile(String objectKey) throws IOException {
                Path tempFile = Files.createTempFile("video-", ".mp4");

                // AWS SDK's toFile operation expects the destination not to exist.
                Files.delete(tempFile);

                try {
                        s3Client.getObject(
                                        GetObjectRequest.builder()
                                                        .bucket(bucketName)
                                                        .key(objectKey)
                                                        .build(),
                                        tempFile);

                        return tempFile;

                } catch (Exception e) {
                        Files.deleteIfExists(tempFile);
                        throw e;
                }
        }

        public void deleteByPrefix(String prefix) {

                var listRequest = software.amazon.awssdk.services.s3.model.ListObjectsV2Request
                                .builder()
                                .bucket(bucketName)
                                .prefix(prefix)
                                .build();

                var paginator = s3Client.listObjectsV2Paginator(listRequest);

                for (var page : paginator) {
                        for (var object : page.contents()) {
                                s3Client.deleteObject(builder -> builder
                                                .bucket(bucketName)
                                                .key(object.key()));
                        }
                }
        }

}
