package com.umustudios.chapter;

import java.time.LocalDateTime;

/** Query projection for the Write dashboard: no chapter text, but the story's id and title. */
public interface WriterChapterRow {
    Long getId();
    Integer getNumber();
    String getTitle();
    ChapterStatus getStatus();
    LocalDateTime getUpdatedAt();
    StoryRef getStory();

    interface StoryRef {
        Long getId();
        String getTitle();
    }
}
