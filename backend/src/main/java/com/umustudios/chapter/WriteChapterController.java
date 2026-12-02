package com.umustudios.chapter;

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

/** Everything under /api/write is for the writer only (see SecurityConfig). */
@RestController
@RequestMapping("/api/write")
class WriteChapterController {

    private final ChapterService service;

    WriteChapterController(ChapterService service) {
        this.service = service;
    }

    /** Dashboard tabs: ?status=DRAFT or ?status=PUBLISHED */
    @GetMapping("/chapters")
    List<WriterChapterSummary> mine(@AuthenticationPrincipal Jwt jwt, @RequestParam ChapterStatus status) {
        return service.mine(userId(jwt), status);
    }

    @PostMapping("/stories/{storyId}/chapters")
    @ResponseStatus(HttpStatus.CREATED)
    WriterChapter create(@AuthenticationPrincipal Jwt jwt, @PathVariable long storyId,
                         @Valid @RequestBody ChapterRequest req) {
        return service.create(userId(jwt), storyId, req);
    }

    @GetMapping("/chapters/{id}")
    WriterChapter get(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        return service.get(userId(jwt), id);
    }

    @PutMapping("/chapters/{id}")
    WriterChapter update(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                         @Valid @RequestBody ChapterRequest req) {
        return service.update(userId(jwt), id, req);
    }

    @PostMapping("/chapters/{id}/publish")
    WriterChapter publish(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        return service.publish(userId(jwt), id);
    }

    @PostMapping("/chapters/{id}/unpublish")
    WriterChapter unpublish(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        return service.unpublish(userId(jwt), id);
    }

    @DeleteMapping("/chapters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        service.delete(userId(jwt), id);
    }

    private static long userId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
