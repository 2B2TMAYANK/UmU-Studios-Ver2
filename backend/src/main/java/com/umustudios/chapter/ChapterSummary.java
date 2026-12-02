package com.umustudios.chapter;

import java.time.LocalDateTime;

/** One line in a story's public chapter list. */
public record ChapterSummary(Long id, int number, String title, LocalDateTime publishedAt) {

    static ChapterSummary from(PublicChapterRow r) {
        return new ChapterSummary(r.getId(), r.getNumber(), r.getTitle(), r.getPublishedAt());
    }
}
