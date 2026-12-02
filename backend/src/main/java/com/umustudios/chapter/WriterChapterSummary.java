package com.umustudios.chapter;

import java.time.LocalDateTime;

/** One line in the Write dashboard's Draft and Published tabs. */
public record WriterChapterSummary(Long id, Long storyId, String storyTitle, int number, String title,
                                   ChapterStatus status, LocalDateTime updatedAt) {

    static WriterChapterSummary from(WriterChapterRow r) {
        return new WriterChapterSummary(r.getId(), r.getStory().getId(), r.getStory().getTitle(),
                r.getNumber(), r.getTitle(), r.getStatus(), r.getUpdatedAt());
    }
}
