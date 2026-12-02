package com.umustudios.notification;

import java.time.LocalDateTime;

public record NotificationDto(Long id, Long storyId, String storyTitle, int chapterNumber, String chapterTitle,
                              boolean read, LocalDateTime createdAt) {

    static NotificationDto from(Notification n) {
        return new NotificationDto(n.getId(), n.getStory().getId(), n.getStory().getTitle(),
                n.getChapter().getNumber(), n.getChapter().getTitle(), n.isRead(), n.getCreatedAt());
    }
}
