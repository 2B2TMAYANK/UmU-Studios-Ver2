package com.umustudios.library;

import com.umustudios.chapter.ChapterRepository;
import com.umustudios.chapter.ChapterStatus;
import com.umustudios.common.ApiException;
import com.umustudios.story.StoryRepository;
import com.umustudios.story.StoryResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LibraryService {

    private final LibraryRepository library;
    private final StoryRepository stories;
    private final ChapterRepository chapters;

    LibraryService(LibraryRepository library, StoryRepository stories, ChapterRepository chapters) {
        this.library = library;
        this.stories = stories;
        this.chapters = chapters;
    }

    @Transactional(readOnly = true)
    public List<LibraryItem> list(long userId) {
        List<LibraryEntry> entries = library.findByUserIdOrderByAddedAtDesc(userId);
        Map<Long, StoryResponse> byId = stories.findWithDetailsByIdIn(entries.stream().map(LibraryEntry::getStoryId).toList())
                .stream().collect(Collectors.toMap(s -> s.getId(), StoryResponse::from));
        Map<Long, LibraryRepository.PublishedCount> counts = library.publishedCounts(userId).stream()
                .collect(Collectors.toMap(LibraryRepository.PublishedCount::getStoryId, Function.identity()));
        Map<Long, Integer> next = new HashMap<>();
        library.nextUnread(userId).forEach(n -> next.put(n.getStoryId(), n.getNext()));

        return entries.stream().map(e -> {
            var count = counts.get(e.getStoryId());
            int published = count == null ? 0 : count.getPublished().intValue();
            Integer unread = next.get(e.getStoryId());
            Integer firstNumber = count == null ? null : count.getFirst();
            Integer open = unread != null ? unread : (e.getLastReadChapter() > 0 ? Integer.valueOf(e.getLastReadChapter()) : firstNumber);
            return new LibraryItem(byId.get(e.getStoryId()), e.getLastReadChapter(), published, unread != null, open);
        }).toList();
    }

    /** Adding a story that is already in the library changes nothing. */
    @Transactional
    public void add(long userId, long storyId) {
        if (!stories.existsById(storyId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Story not found");
        }
        if (!library.existsById(new LibraryEntry.Key(userId, storyId))) {
            library.save(new LibraryEntry(userId, storyId));
        }
    }

    @Transactional
    public void remove(long userId, long storyId) {
        library.deleteById(new LibraryEntry.Key(userId, storyId));
    }

    /** Called when the reader opens a chapter of a story in their library. */
    @Transactional
    public void markRead(long userId, long storyId, int number) {
        LibraryEntry entry = library.findById(new LibraryEntry.Key(userId, storyId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Story is not in your library"));
        if (!chapters.existsByStory_IdAndNumberAndStatus(storyId, number, ChapterStatus.PUBLISHED)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Chapter not found");
        }
        entry.readUpTo(number);
    }
}
