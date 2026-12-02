package com.umustudios.user;

import java.time.LocalDateTime;

/** The logged-in user as the client sees it. The password hash never leaves the server. */
public record UserDto(Long id, String name, String handle, String email, Role role,
                      String bio, String avatarUrl, LocalDateTime joinedAt) {

    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getName(), u.getHandle(), u.getEmail(), u.getRole(),
                u.getBio(), u.getAvatarUrl(), u.getJoinedAt());
    }
}
