package com.umustudios.notification;

import com.umustudios.chapter.Chapter;
import com.umustudios.chapter.ChapterStatus;
import com.umustudios.common.ApiException;
import com.umustudios.library.LibraryRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notifications;
    private final LibraryRepository library;

    NotificationService(NotificationRepository notifications, LibraryRepository library) {
        this.notifications = notifications;
        this.library = library;
    }

    /** Tells every reader who has the story in their library (not the author) about a new chapter. */
    @Transactional
    public void notifyNewChapter(Chapter chapter) {
        var story = chapter.getStory();
        List<Notification> created = library.readerIds(story.getId(), story.getAuthor().getId()).stream()
                .map(userId -> new Notification(userId, chapter)).toList();
        notifications.saveAll(created);
    }

    @Transactional(readOnly = true)
    public InboxResponse inbox(long userId) {
        var list = notifications.findTop50ByUserIdAndChapter_StatusOrderByCreatedAtDescIdDesc(userId, ChapterStatus.PUBLISHED)
                .stream().map(NotificationDto::from).toList();
        return new InboxResponse(notifications.countByUserIdAndReadFalseAndChapter_Status(userId, ChapterStatus.PUBLISHED), list);
    }

    @Transactional
    public void markRead(long userId, long id) {
        if (notifications.markRead(id, userId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Notification not found");
        }
    }

    @Transactional
    public void markAllRead(long userId) {
        notifications.markAllRead(userId);
    }
}
