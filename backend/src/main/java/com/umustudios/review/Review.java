package com.umustudios.review;

import com.umustudios.story.Story;
import com.umustudios.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "story_id")
    private Story story;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    /** 1 to 5 for readers. Empty for the story's author, who leaves a note instead of a rating. */
    private Integer rating;

    private String text;
    private LocalDateTime createdAt;

    protected Review() {
    }

    public Review(Story story, User user) {
        this.story = story;
        this.user = user;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void set(Integer rating, String text) {
        this.rating = rating;
        this.text = text;
    }

    public Long getId() { return id; }
    public Story getStory() { return story; }
    public User getUser() { return user; }
    public Integer getRating() { return rating; }
    public String getText() { return text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
