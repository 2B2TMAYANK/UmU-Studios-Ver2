package com.umustudios.library;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;

/** One story in one reader's library, with the last chapter number they opened. */
@Entity
@Table(name = "library")
@IdClass(LibraryEntry.Key.class)
public class LibraryEntry {

    public record Key(Long userId, Long storyId) implements Serializable {
    }

    @Id
    private Long userId;

    @Id
    private Long storyId;

    private int lastReadChapter;
    private LocalDateTime addedAt;

    protected LibraryEntry() {
    }

    public LibraryEntry(Long userId, Long storyId) {
        this.userId = userId;
        this.storyId = storyId;
    }

    @PrePersist
    void onCreate() {
        addedAt = LocalDateTime.now();
    }

    /** Progress only moves forward, so re-reading an old chapter does not lose the place. */
    public void readUpTo(int number) {
        lastReadChapter = Math.max(lastReadChapter, number);
    }

    public Long getUserId() { return userId; }
    public Long getStoryId() { return storyId; }
    public int getLastReadChapter() { return lastReadChapter; }
    public LocalDateTime getAddedAt() { return addedAt; }
}
