
package com.abhay.videostreaming.processing;

import com.abhay.videostreaming.dto.MediaMetadata;
import com.abhay.videostreaming.dto.SubtitleTrackMetadata;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class SubtitleProcessingService {

    private final FFmpegProcessService ffmpegProcessService;

    public SubtitleProcessingService(
            FFmpegProcessService ffmpegProcessService) {
        this.ffmpegProcessService = ffmpegProcessService;
    }

    public List<Path> extractSubtitles(
            Path inputFile,
            Path outputDirectory,
            MediaMetadata metadata)
            throws IOException, InterruptedException {

        List<Path> extractedFiles = new ArrayList<>();

        int outputIndex = 0;

        for (SubtitleTrackMetadata track : metadata.subtitleTracks()) {

            String codec = track.codec();

            // Skip unsupported subtitle formats.
            if (codec == null ||
                    !(codec.equalsIgnoreCase("subrip")
                            || codec.equalsIgnoreCase("ass")
                            || codec.equalsIgnoreCase("ssa")
                            || codec.equalsIgnoreCase("webvtt"))) {
                continue;
            }

            String language = track.language();

            if (language == null || language.isBlank()
                    || language.equalsIgnoreCase("und")) {
                language = "und";
            }

            language = language.replaceAll(
                    "[^a-zA-Z0-9_-]", "_");

            String filename = String.format(
                    "subtitle_%02d_%s.vtt",
                    outputIndex,
                    language);

            Path outputFile = outputDirectory.resolve(filename);

            List<String> arguments = List.of(
                    "-y",
                    "-i", inputFile.toAbsolutePath().toString(),
                    "-map", "0:" + track.index(),
                    "-c:s", "webvtt",
                    outputFile.toAbsolutePath().toString());

            ffmpegProcessService.execute(
                    arguments,
                    outputDirectory);

            extractedFiles.add(outputFile);
            outputIndex++;
        }

        return extractedFiles;
    }
}
