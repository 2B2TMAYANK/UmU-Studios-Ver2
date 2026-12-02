package com.umustudios.author;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AuthorController {

    private final AuthorService service;

    AuthorController(AuthorService service) {
        this.service = service;
    }

    /** Public Author page header. */
    @GetMapping("/api/authors/{id}")
    AuthorProfile profile(@PathVariable long id) {
        return service.profile(id);
    }

    /** The writer's own numbers for the Write dashboard (writers only, see SecurityConfig). */
    @GetMapping("/api/write/stats")
    DashboardStats dashboard(@AuthenticationPrincipal Jwt jwt) {
        return service.dashboard(Long.parseLong(jwt.getSubject()));
    }
}
