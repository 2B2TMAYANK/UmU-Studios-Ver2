package com.umustudios.review;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stories/{storyId}/reviews")
class ReviewController {

    private final ReviewService service;

    ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping
    ReviewsResponse list(@PathVariable long storyId) {
        return service.list(storyId);
    }

    @PutMapping("/mine")
    ReviewDto save(@AuthenticationPrincipal Jwt jwt, @PathVariable long storyId, @Valid @RequestBody ReviewRequest req) {
        return service.save(Long.parseLong(jwt.getSubject()), storyId, req);
    }

    @DeleteMapping("/mine")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long storyId) {
        service.delete(Long.parseLong(jwt.getSubject()), storyId);
    }
}
