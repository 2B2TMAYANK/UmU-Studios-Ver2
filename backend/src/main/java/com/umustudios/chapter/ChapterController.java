package com.umustudios.chapter;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public reading: published chapters only. */
@RestController
@RequestMapping("/api/stories/{storyId}/chapters")
class ChapterController {

    private final ChapterService service;

    ChapterController(ChapterService service) {
        this.service = service;
    }

    @GetMapping
    List<ChapterSummary> list(@PathVariable long storyId) {
        return service.publishedList(storyId);
    }

    @GetMapping("/{number}")
    ChapterRead read(@PathVariable long storyId, @PathVariable int number) {
        return service.read(storyId, number);
    }
}
