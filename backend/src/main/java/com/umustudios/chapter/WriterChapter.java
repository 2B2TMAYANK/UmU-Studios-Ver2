package com.umustudios.chapter;

import java.time.LocalDateTime;

/** A chapter as its writer sees it in the editor, drafts included. */
public record WriterChapter(Long id, Long storyId, String storyTitle, int number, String title, String body,
                            ChapterStatus status, LocalDateTime publishedAt, LocalDateTime updatedAt) {

    static WriterChapter from(Chapter c) {
        return new WriterChapter(c.getId(), c.getStory().getId(), c.getStory().getTitle(), c.getNumber(),
                c.getTitle(), c.getBody(), c.getStatus(), c.getPublishedAt(), c.getUpdatedAt());
    }
}
