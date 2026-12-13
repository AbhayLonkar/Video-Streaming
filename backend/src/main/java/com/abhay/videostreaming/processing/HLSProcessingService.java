
package com.abhay.videostreaming.processing;

import com.abhay.videostreaming.dto.AudioTrackMetadata;
import com.abhay.videostreaming.dto.MediaMetadata;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class HLSProcessingService {

    private final FFmpegProcessService ffmpegProcessService;

    public HLSProcessingService(
            FFmpegProcessService ffmpegProcessService) {
        this.ffmpegProcessService = ffmpegProcessService;
    }

    public Path generateHLS(
            Path inputFile,
            Path outputDirectory,
            MediaMetadata metadata,
            List<Path> subtitleFiles)
            throws IOException, InterruptedException {

        Path videoDirectory = Files.createDirectories(
                outputDirectory.resolve("video"));

        Path audioDirectory = Files.createDirectories(
                outputDirectory.resolve("audio"));

        Path subtitleDirectory = Files.createDirectories(
                outputDirectory.resolve("subtitles"));

        generateVideoPlaylist(inputFile, videoDirectory);

        List<String> masterLines = new ArrayList<>();

        masterLines.add("#EXTM3U");
        masterLines.add("#EXT-X-VERSION:3");

        List<AudioTrackMetadata> audioTracks = metadata.audioTracks();

        for (int i = 0; i < audioTracks.size(); i++) {

            AudioTrackMetadata track = audioTracks.get(i);

            String language = normalizeLanguage(track.language());

            String folderName = String.format(
                    "%02d-%s", i, language);

            Path trackDirectory = Files.createDirectories(
                    audioDirectory.resolve(folderName));

            generateAudioPlaylist(
                    inputFile, track, trackDirectory);

            String playlistPath = "audio/" + folderName + "/playlist.m3u8";

            String name = track.title() != null
                    && !track.title().isBlank()
                            ? track.title().replace("\"", "")
                            : language.toUpperCase(Locale.ROOT);

            masterLines.add(
                    "#EXT-X-MEDIA:TYPE=AUDIO"
                            + ",GROUP-ID=\"audio\""
                            + ",NAME=\"" + name + "\""
                            + ",LANGUAGE=\"" + language + "\""
                            + ",DEFAULT=" + (track.isDefault()
                                    ? "YES"
                                    : "NO")
                            + ",AUTOSELECT=YES"
                            + ",URI=\"" + playlistPath + "\"");
        }

        for (int i = 0; i < subtitleFiles.size(); i++) {

            Path subtitleFile = subtitleFiles.get(i);

            String filename = subtitleFile.getFileName().toString();

            String language = filename
                    .replaceFirst("^subtitle_\\d+_", "")
                    .replaceFirst("\\.vtt$", "");

            String playlistName = String.format("subtitle_%02d.m3u8", i);

            String subtitleName = language.toUpperCase(Locale.ROOT);

            // Copy VTT into the subtitle directory.
            Path destination = subtitleDirectory.resolve(filename);

            if (!subtitleFile.toAbsolutePath()
                    .equals(destination.toAbsolutePath())) {
                Files.copy(
                        subtitleFile,
                        destination,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            Path subtitlePlaylist = subtitleDirectory.resolve(playlistName);

            List<String> playlistLines = List.of(
                    "#EXTM3U",
                    "#EXT-X-VERSION:3",
                    "#EXT-X-TARGETDURATION:3600",
                    "#EXT-X-MEDIA-SEQUENCE:0",
                    "#EXT-X-PLAYLIST-TYPE:VOD",
                    "#EXTINF:3600.0,",
                    filename,
                    "#EXT-X-ENDLIST");

            Files.write(
                    subtitlePlaylist,
                    playlistLines,
                    StandardCharsets.UTF_8);

            masterLines.add(
                    "#EXT-X-MEDIA:TYPE=SUBTITLES"
                            + ",GROUP-ID=\"subs\""
                            + ",NAME=\"" + subtitleName + "\""
                            + ",LANGUAGE=\"" + language + "\""
                            + ",DEFAULT=NO"
                            + ",AUTOSELECT=YES"
                            + ",FORCED=NO"
                            + ",URI=\"subtitles/" + playlistName + "\"");
        }

        String streamInfo = "#EXT-X-STREAM-INF:BANDWIDTH=3000000";

        if (!audioTracks.isEmpty()) {
            streamInfo += ",AUDIO=\"audio\"";
        }

        if (!subtitleFiles.isEmpty()) {
            streamInfo += ",SUBTITLES=\"subs\"";
        }

        masterLines.add(streamInfo);
        masterLines.add("video/playlist.m3u8");

        Path masterPlaylist = outputDirectory.resolve("master.m3u8");

        Files.write(
                masterPlaylist,
                masterLines,
                StandardCharsets.UTF_8);

        return masterPlaylist;
    }

    private void generateVideoPlaylist(
            Path inputFile,
            Path outputDirectory)
            throws IOException, InterruptedException {

        ffmpegProcessService.execute(
                List.of(
                        "-y",
                        "-i", inputFile.toAbsolutePath().toString(),
                        "-map", "0:v:0",
                        "-c:v", "copy",
                        "-an",
                        "-sn",
                        "-f", "hls",
                        "-hls_time", "6",
                        "-hls_playlist_type", "vod",
                        "-hls_segment_filename",
                        outputDirectory.resolve("segment_%05d.ts").toString(),
                        outputDirectory.resolve("playlist.m3u8").toString()),
                outputDirectory);
    }

    private void generateAudioPlaylist(
            Path inputFile,
            AudioTrackMetadata track,
            Path outputDirectory)
            throws IOException, InterruptedException {

        ffmpegProcessService.execute(
                List.of(
                        "-y",
                        "-i", inputFile.toAbsolutePath().toString(),
                        "-map", "0:" + track.index(),
                        "-vn",
                        "-c:a", "aac",
                        "-b:a", "192k",
                        "-f", "hls",
                        "-hls_time", "6",
                        "-hls_playlist_type", "vod",
                        "-hls_segment_filename",
                        outputDirectory.resolve("segment_%05d.ts").toString(),
                        outputDirectory.resolve("playlist.m3u8").toString()),
                outputDirectory);
    }

    private String normalizeLanguage(String language) {

        if (language == null || language.isBlank()
                || language.equalsIgnoreCase("und")) {
            return "und";
        }

        return language.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9_-]", "_");
    }
}
