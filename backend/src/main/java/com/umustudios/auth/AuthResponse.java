package com.umustudios.auth;

import com.umustudios.user.UserDto;

public record AuthResponse(String token, UserDto user) {
}
