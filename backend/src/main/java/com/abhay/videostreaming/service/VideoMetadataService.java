
package com.abhay.videostreaming.service;

import com.abhay.videostreaming.dto.AudioTrackMetadata;
import com.abhay.videostreaming.dto.MediaMetadata;
import com.abhay.videostreaming.dto.SubtitleTrackMetadata;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class VideoMetadataService {

    @Value("${app.ffprobe.path}")
    private String ffprobePath;

    private final ObjectMapper objectMapper;

    public VideoMetadataService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public long extractDuration(Path videoFile)
            throws IOException, InterruptedException {

        return extractMetadata(videoFile).duration();
    }

    public MediaMetadata extractMetadata(Path videoFile)
            throws IOException, InterruptedException {

        ProcessBuilder processBuilder = new ProcessBuilder(
                ffprobePath,
                "-v", "error",
                "-show_entries",
                "format=duration:stream=index,codec_type,codec_name,width,height,channels:stream_tags=language,title:stream_disposition=default",
                "-of", "json",
                videoFile.toAbsolutePath().toString());

        Process process = processBuilder.start();

        boolean completed = process.waitFor(60, TimeUnit.SECONDS);

        if (!completed) {
            process.destroyForcibly();
            throw new IOException("FFprobe timed out");
        }

        String output = new String(
                process.getInputStream().readAllBytes()).trim();

        String errorOutput = new String(
                process.getErrorStream().readAllBytes()).trim();

        if (process.exitValue() != 0 || output.isBlank()) {
            throw new IOException(
                    "FFprobe failed: " + errorOutput);
        }

        JsonNode root = objectMapper.readTree(output);

        JsonNode format = root.path("format");
        double durationValue = format.path("duration").asDouble(-1);

        if (durationValue < 0) {
            throw new IOException("Video duration unavailable");
        }

        long duration = Math.round(durationValue);

        String videoCodec = null;
        Integer width = null;
        Integer height = null;

        List<AudioTrackMetadata> audioTracks = new ArrayList<>();
        List<SubtitleTrackMetadata> subtitleTracks = new ArrayList<>();

        for (JsonNode stream : root.path("streams")) {

            int index = stream.path("index").asInt();

            String codecType = stream.path("codec_type").asText();
            String codec = stream.path("codec_name").asText(null);

            JsonNode tags = stream.path("tags");
            JsonNode disposition = stream.path("disposition");

            String language = tags.path("language").asText("und");
            String title = tags.path("title").asText(null);

            boolean isDefault = disposition.path("default").asInt(0) == 1;

            switch (codecType) {

                case "video" -> {
                    if (videoCodec == null) {
                        videoCodec = codec;
                        width = stream.path("width").asInt();
                        height = stream.path("height").asInt();
                    }
                }

                case "audio" -> audioTracks.add(
                        new AudioTrackMetadata(
                                index,
                                language,
                                title,
                                codec,
                                stream.has("channels")
                                        ? stream.path("channels").asInt()
                                        : null,
                                isDefault));

                case "subtitle" -> subtitleTracks.add(
                        new SubtitleTrackMetadata(
                                index,
                                language,
                                title,
                                codec,
                                isDefault));

                default -> {
                    // Ignore other stream types.
                }
            }
        }

        if (videoCodec == null) {
            throw new IOException("No video stream found");
        }

        return new MediaMetadata(
                duration,
                videoCodec,
                width,
                height,
                audioTracks,
                subtitleTracks);
    }
}
