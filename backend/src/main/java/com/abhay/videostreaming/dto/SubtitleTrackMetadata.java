
package com.abhay.videostreaming.dto;

public record SubtitleTrackMetadata(
        int index,
        String language,
        String title,
        String codec,
        boolean isDefault) {
}
