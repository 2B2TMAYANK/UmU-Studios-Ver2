package com.umustudios.story;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stories")
class StoryController {

    private final StoryService service;

    StoryController(StoryService service) {
        this.service = service;
    }

    /** Public list. All filters are optional: ?type=ORIGINAL&genre=Fantasy&q=lantern&authorId=1 */
    @GetMapping
    List<StoryResponse> list(@RequestParam(required = false) StoryType type,
                             @RequestParam(required = false) String genre,
                             @RequestParam(required = false) String q,
                             @RequestParam(required = false) Long authorId) {
        return service.list(type, genre, q, authorId);
    }

    /** The logged-in writer's own stories, for the Write dashboard. */
    @GetMapping("/mine")
    List<StoryResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.list(null, null, null, userId(jwt));
    }

    @GetMapping("/{id}")
    StoryResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    StoryResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody StoryRequest req) {
        return service.create(userId(jwt), req);
    }

    @PutMapping("/{id}")
    StoryResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable long id, @Valid @RequestBody StoryRequest req) {
        return service.update(id, userId(jwt), req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        service.delete(id, userId(jwt));
    }

    private static long userId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
