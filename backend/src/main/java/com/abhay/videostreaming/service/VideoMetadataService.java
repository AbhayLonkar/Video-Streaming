
package com.abhay.videostreaming.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@Service
public class VideoMetadataService {

    @Value("${app.ffprobe.path}")
    private String ffprobePath;

    public long extractDuration(Path videoFile)
            throws IOException, InterruptedException {

        ProcessBuilder processBuilder = new ProcessBuilder(
                ffprobePath,
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                videoFile.toAbsolutePath().toString());

        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        boolean completed = process.waitFor(30, TimeUnit.SECONDS);

        if (!completed) {
            process.destroyForcibly();
            throw new IOException("FFprobe timed out");
        }

        String output = new String(
                process.getInputStream().readAllBytes()).trim();

        if (process.exitValue() != 0 || output.isBlank()) {
            throw new IOException("Failed to extract video duration: " + output);
        }

        try {
            double duration = Double.parseDouble(output);
            return Math.round(duration);
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid video duration: " + output);
        }
    }
}
