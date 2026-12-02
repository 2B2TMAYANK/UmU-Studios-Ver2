package com.umustudios.story;

import com.umustudios.genre.Genre;
import com.umustudios.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "stories")
public class Story {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    private String title;

    @Enumerated(EnumType.STRING)
    private StoryType type;

    private String fandom;

    @Column(length = 5000)
    private String synopsis;

    private String coverUrl;
    private long views;
    private LocalDateTime createdAt;

    @ManyToMany
    @JoinTable(name = "story_genres",
            joinColumns = @JoinColumn(name = "story_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id"))
    private Set<Genre> genres = new LinkedHashSet<>();

    protected Story() {
    }

    public Story(User author) {
        this.author = author;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    /** Sets everything the writer can edit. Used for both create and update. */
    public void apply(String title, StoryType type, String fandom, String synopsis, String coverUrl, Set<Genre> genres) {
        this.title = title;
        this.type = type;
        this.fandom = fandom;
        this.synopsis = synopsis;
        this.coverUrl = coverUrl;
        this.genres = new LinkedHashSet<>(genres);
    }

    public Long getId() { return id; }
    public User getAuthor() { return author; }
    public String getTitle() { return title; }
    public StoryType getType() { return type; }
    public String getFandom() { return fandom; }
    public String getSynopsis() { return synopsis; }
    public String getCoverUrl() { return coverUrl; }
    public long getViews() { return views; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Set<Genre> getGenres() { return genres; }
}
