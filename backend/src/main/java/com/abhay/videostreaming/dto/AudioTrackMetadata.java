
package com.abhay.videostreaming.dto;

public record AudioTrackMetadata(
        int index,
        String language,
        String title,
        String codec,
        Integer channels,
        boolean isDefault) {
}
