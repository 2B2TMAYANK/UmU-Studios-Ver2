package com.umustudios.user;

/** The public part of a user, shown next to their stories. */
public record AuthorDto(Long id, String name, String handle, String avatarUrl) {

    public static AuthorDto from(User u) {
        return new AuthorDto(u.getId(), u.getName(), u.getHandle(), u.getAvatarUrl());
    }
}
