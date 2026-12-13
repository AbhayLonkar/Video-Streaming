
package com.abhay.videostreaming.processing;

import com.abhay.videostreaming.dto.AudioTrackMetadata;
import com.abhay.videostreaming.dto.MediaMetadata;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class AudioProcessingService {

    private final FFmpegProcessService ffmpegProcessService;

    public AudioProcessingService(
            FFmpegProcessService ffmpegProcessService) {
        this.ffmpegProcessService = ffmpegProcessService;
    }

    public List<Path> extractAudioTracks(
            Path inputFile,
            Path outputDirectory,
            MediaMetadata metadata)
            throws IOException, InterruptedException {

        List<Path> extractedFiles = new ArrayList<>();

        List<AudioTrackMetadata> tracks = metadata.audioTracks();

        for (int i = 0; i < tracks.size(); i++) {

            AudioTrackMetadata track = tracks.get(i);

            String language = track.language();

            if (language == null || language.isBlank()
                    || language.equalsIgnoreCase("und")) {
                language = "und";
            }

            String filename = String.format(
                    "audio_%02d_%s.m4a",
                    i,
                    language.replaceAll("[^a-zA-Z0-9_-]", "_"));

            Path outputFile = outputDirectory.resolve(filename);

            List<String> arguments = List.of(
                    "-y",
                    "-i", inputFile.toAbsolutePath().toString(),
                    "-map", "0:" + track.index(),
                    "-vn",
                    "-c:a", "aac",
                    "-b:a", "192k",
                    "-ac", "2",
                    "-movflags", "+faststart",
                    outputFile.toAbsolutePath().toString());

            ffmpegProcessService.execute(
                    arguments,
                    outputDirectory);

            extractedFiles.add(outputFile);
        }

        return extractedFiles;
    }
}
