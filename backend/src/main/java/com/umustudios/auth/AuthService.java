package com.umustudios.auth;

import com.umustudios.common.ApiException;
import com.umustudios.user.Role;
import com.umustudios.user.User;
import com.umustudios.user.UserDto;
import com.umustudios.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Everyone who signs up is a reader. The writer role is set in the database. */
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered");
        }
        if (users.existsByHandleIgnoreCase(req.handle())) {
            throw new ApiException(HttpStatus.CONFLICT, "That handle is taken");
        }
        User user = users.save(new User(req.name().trim(), req.handle(), email,
                encoder.encode(req.password()), Role.READER));
        return new AuthResponse(jwt.issue(user), UserDto.from(user));
    }

    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim())
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return new AuthResponse(jwt.issue(user), UserDto.from(user));
    }

    public UserDto me(long userId) {
        return users.findById(userId).map(UserDto::from)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists"));
    }
}
