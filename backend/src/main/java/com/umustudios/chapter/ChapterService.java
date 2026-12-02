package com.umustudios.chapter;

import com.umustudios.common.ApiException;
import com.umustudios.notification.NotificationService;
import com.umustudios.story.Story;
import com.umustudios.story.StoryRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChapterService {

    private final ChapterRepository chapters;
    private final StoryRepository stories;
    private final NotificationService notifications;

    ChapterService(ChapterRepository chapters, StoryRepository stories, NotificationService notifications) {
        this.chapters = chapters;
        this.stories = stories;
        this.notifications = notifications;
    }

    // ---------- public reading ----------

    @Transactional(readOnly = true)
    public List<ChapterSummary> publishedList(long storyId) {
        requireStory(storyId);
        return chapters.findByStory_IdAndStatusOrderByNumberAsc(storyId, ChapterStatus.PUBLISHED)
                .stream().map(ChapterSummary::from).toList();
    }

    /** Opening a chapter counts as one view of its story. */
    @Transactional
    public ChapterRead read(long storyId, int number) {
        Chapter c = chapters.findByStory_IdAndNumberAndStatus(storyId, number, ChapterStatus.PUBLISHED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Chapter not found"));
        stories.incrementViews(storyId);
        return new ChapterRead(c.getId(), storyId, c.getStory().getTitle(), c.getNumber(), c.getTitle(), c.getBody(),
                c.getPublishedAt(), chapters.previousNumber(storyId, number), chapters.nextNumber(storyId, number));
    }

    // ---------- writer ----------

    @Transactional(readOnly = true)
    public List<WriterChapterSummary> mine(long userId, ChapterStatus status) {
        return chapters.findByStory_Author_IdAndStatusOrderByUpdatedAtDesc(userId, status)
                .stream().map(WriterChapterSummary::from).toList();
    }

    @Transactional
    public WriterChapter create(long userId, long storyId, ChapterRequest req) {
        Story story = stories.findById(storyId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Story not found"));
        if (!story.getAuthor().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This is not your story");
        }
        int number = chapters.maxNumber(storyId) + 1;
        return WriterChapter.from(chapters.save(new Chapter(story, number, req.title().trim(), req.body())));
    }

    @Transactional(readOnly = true)
    public WriterChapter get(long userId, long id) {
        return WriterChapter.from(owned(id, userId));
    }

    @Transactional
    public WriterChapter update(long userId, long id, ChapterRequest req) {
        Chapter c = owned(id, userId);
        c.edit(req.title().trim(), req.body());
        return WriterChapter.from(c);
    }

    @Transactional
    public WriterChapter publish(long userId, long id) {
        Chapter c = owned(id, userId);
        if (c.getBody().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "body: a chapter needs text before it can be published");
        }
        boolean firstTime = c.getPublishedAt() == null;
        c.publish();
        if (firstTime) {
            notifications.notifyNewChapter(c);
        }
        return WriterChapter.from(c);
    }

    @Transactional
    public WriterChapter unpublish(long userId, long id) {
        Chapter c = owned(id, userId);
        c.unpublish();
        return WriterChapter.from(c);
    }

    @Transactional
    public void delete(long userId, long id) {
        chapters.delete(owned(id, userId));
    }

    private Chapter owned(long id, long userId) {
        Chapter c = chapters.findWithStoryById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Chapter not found"));
        if (!c.getStory().getAuthor().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This is not your chapter");
        }
        return c;
    }

    private void requireStory(long storyId) {
        if (!stories.existsById(storyId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Story not found");
        }
    }
}
