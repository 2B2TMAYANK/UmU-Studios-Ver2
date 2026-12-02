package com.umustudios.comment;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
class CommentController {

    private final CommentService service;

    CommentController(CommentService service) {
        this.service = service;
    }

    @GetMapping("/api/chapters/{chapterId}/comments")
    List<CommentDto> list(@PathVariable long chapterId) {
        return service.list(chapterId);
    }

    @PostMapping("/api/chapters/{chapterId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    CommentDto post(@AuthenticationPrincipal Jwt jwt, @PathVariable long chapterId, @Valid @RequestBody CommentRequest req) {
        return service.post(Long.parseLong(jwt.getSubject()), chapterId, req);
    }

    @DeleteMapping("/api/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        service.delete(Long.parseLong(jwt.getSubject()), id);
    }
}
