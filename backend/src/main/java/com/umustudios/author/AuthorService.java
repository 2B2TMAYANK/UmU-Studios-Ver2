package com.umustudios.author;

import com.umustudios.chapter.ChapterRepository;
import com.umustudios.chapter.ChapterStatus;
import com.umustudios.common.ApiException;
import com.umustudios.library.LibraryRepository;
import com.umustudios.story.StoryRepository;
import com.umustudios.user.AuthorDto;
import com.umustudios.user.UserRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthorService {

    private final UserRepository users;
    private final StoryRepository stories;
    private final ChapterRepository chapters;
    private final LibraryRepository library;

    AuthorService(UserRepository users, StoryRepository stories, ChapterRepository chapters, LibraryRepository library) {
        this.users = users;
        this.stories = stories;
        this.chapters = chapters;
        this.library = library;
    }

    @Transactional(readOnly = true)
    public AuthorProfile profile(long authorId) {
        var user = users.findById(authorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Author not found"));
        return new AuthorProfile(AuthorDto.from(user), user.getBio(), user.getJoinedAt(), Totals.of(stats(authorId)));
    }

    @Transactional(readOnly = true)
    public DashboardStats dashboard(long authorId) {
        List<StoryStat> list = stats(authorId);
        return new DashboardStats(Totals.of(list), list);
    }

    /** One entry per story of the author, newest first, built from three grouped queries. */
    private List<StoryStat> stats(long authorId) {
        Map<Long, Integer> published = new HashMap<>();
        Map<Long, Integer> drafts = new HashMap<>();
        chapters.countsByStatus(authorId).forEach(c ->
                (c.getStatus() == ChapterStatus.PUBLISHED ? published : drafts).put(c.getStoryId(), c.getTotal().intValue()));
        Map<Long, Long> inLibraries = new HashMap<>();
        library.countsForAuthor(authorId).forEach(c -> inLibraries.put(c.getStoryId(), c.getTotal()));

        return stories.findByAuthor_IdOrderByCreatedAtDesc(authorId).stream()
                .map(s -> new StoryStat(s.getId(), s.getTitle(), s.getViews(), inLibraries.getOrDefault(s.getId(), 0L),
                        published.getOrDefault(s.getId(), 0), drafts.getOrDefault(s.getId(), 0)))
                .toList();
    }
}
