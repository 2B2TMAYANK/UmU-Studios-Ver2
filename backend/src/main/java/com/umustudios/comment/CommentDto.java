package com.umustudios.comment;

import com.umustudios.user.AuthorDto;
import java.time.LocalDateTime;

public record CommentDto(Long id, AuthorDto user, String body, LocalDateTime createdAt) {

    static CommentDto from(Comment c) {
        return new CommentDto(c.getId(), AuthorDto.from(c.getUser()), c.getBody(), c.getCreatedAt());
    }
}
