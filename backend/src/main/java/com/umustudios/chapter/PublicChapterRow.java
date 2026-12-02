package com.umustudios.chapter;

import java.time.LocalDateTime;

/** Query projection: a chapter without its text, for chapter lists. */
public interface PublicChapterRow {
    Long getId();
    Integer getNumber();
    String getTitle();
    LocalDateTime getPublishedAt();
}
