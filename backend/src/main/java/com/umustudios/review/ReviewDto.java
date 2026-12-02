package com.umustudios.review;

import com.umustudios.user.AuthorDto;
import java.time.LocalDateTime;

public record ReviewDto(Long id, AuthorDto user, boolean byAuthor, Integer rating, String text, LocalDateTime createdAt) {

    static ReviewDto from(Review r, long storyAuthorId) {
        return new ReviewDto(r.getId(), AuthorDto.from(r.getUser()), r.getUser().getId() == storyAuthorId,
                r.getRating(), r.getText(), r.getCreatedAt());
    }
}
