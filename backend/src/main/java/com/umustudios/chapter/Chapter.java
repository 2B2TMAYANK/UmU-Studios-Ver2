package com.umustudios.chapter;

import com.umustudios.story.Story;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "chapters")
public class Chapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "story_id")
    private Story story;

    private int number;
    private String title;

    @Column(length = 100000)
    private String body;

    @Enumerated(EnumType.STRING)
    private ChapterStatus status = ChapterStatus.DRAFT;

    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;

    protected Chapter() {
    }

    public Chapter(Story story, int number, String title, String body) {
        this.story = story;
        this.number = number;
        this.title = title;
        this.body = body;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = LocalDateTime.now();
    }

    public void edit(String title, String body) {
        this.title = title;
        this.body = body;
    }

    /** Publishing again after an unpublish keeps the first publish date. */
    public void publish() {
        status = ChapterStatus.PUBLISHED;
        if (publishedAt == null) {
            publishedAt = LocalDateTime.now();
        }
    }

    public void unpublish() {
        status = ChapterStatus.DRAFT;
    }

    public Long getId() { return id; }
    public Story getStory() { return story; }
    public int getNumber() { return number; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public ChapterStatus getStatus() { return status; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
