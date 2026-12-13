
package com.abhay.videostreaming.processing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class FFmpegProcessService {

    @Value("${app.ffmpeg.path}")
    private String ffmpegPath;

    public void execute(List<String> arguments, Path workingDirectory)
            throws IOException, InterruptedException {

        List<String> command = new java.util.ArrayList<>();
        command.add(ffmpegPath);
        command.addAll(arguments);

        ProcessBuilder processBuilder = new ProcessBuilder(command);

        processBuilder.directory(workingDirectory.toFile());
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        String output;

        try (var input = process.getInputStream()) {
            boolean completed = process.waitFor(2, TimeUnit.HOURS);

            if (!completed) {
                process.destroyForcibly();
                throw new IOException("FFmpeg processing timed out");
            }

            output = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8);
        }

        if (process.exitValue() != 0) {
            throw new IOException(
                    "FFmpeg failed with exit code "
                            + process.exitValue()
                            + "\n"
                            + output);
        }
    }
}
