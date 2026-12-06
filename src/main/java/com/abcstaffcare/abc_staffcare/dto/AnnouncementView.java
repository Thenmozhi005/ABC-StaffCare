package com.abcstaffcare.abc_staffcare.dto;

import java.time.LocalDateTime;

public record AnnouncementView(
        String title,
        String description,
        LocalDateTime publishedAt) {
}
