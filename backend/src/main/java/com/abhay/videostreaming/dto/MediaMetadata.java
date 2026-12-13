
package com.abhay.videostreaming.dto;

import java.util.List;

public record MediaMetadata(
        long duration,
        String videoCodec,
        Integer width,
        Integer height,
        List<AudioTrackMetadata> audioTracks,
        List<SubtitleTrackMetadata> subtitleTracks) {
}
