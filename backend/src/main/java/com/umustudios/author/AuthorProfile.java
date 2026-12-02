package com.umustudios.author;

import com.umustudios.user.AuthorDto;
import java.time.LocalDateTime;

/** The public Author page header: who they are and their totals. Their stories come from /api/stories?authorId=. */
public record AuthorProfile(AuthorDto author, String bio, LocalDateTime joinedAt, Totals totals) {
}
