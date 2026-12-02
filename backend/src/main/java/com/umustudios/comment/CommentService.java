package com.umustudios.comment;

import com.umustudios.chapter.Chapter;
import com.umustudios.chapter.ChapterRepository;
import com.umustudios.chapter.ChapterStatus;
import com.umustudios.common.ApiException;
import com.umustudios.user.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

    private final CommentRepository comments;
    private final ChapterRepository chapters;
    private final UserRepository users;

    CommentService(CommentRepository comments, ChapterRepository chapters, UserRepository users) {
        this.comments = comments;
        this.chapters = chapters;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<CommentDto> list(long chapterId) {
        requirePublished(chapterId);
        return comments.findByChapter_IdOrderByCreatedAtDesc(chapterId).stream().map(CommentDto::from).toList();
    }

    @Transactional
    public CommentDto post(long userId, long chapterId, CommentRequest req) {
        requirePublished(chapterId);
        Chapter chapter = chapters.getReferenceById(chapterId);
        Comment saved = comments.save(new Comment(chapter, users.getReferenceById(userId), req.body().trim()));
        return CommentDto.from(saved);
    }

    /** A comment can be deleted by whoever wrote it, or by the author of the story it is under. */
    @Transactional
    public void delete(long userId, long commentId) {
        Comment c = comments.findWithOwnersById(commentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Comment not found"));
        boolean mine = c.getUser().getId().equals(userId);
        boolean storyAuthor = c.getChapter().getStory().getAuthor().getId().equals(userId);
        if (!mine && !storyAuthor) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot delete this comment");
        }
        comments.delete(c);
    }

    private void requirePublished(long chapterId) {
        if (!chapters.existsByIdAndStatus(chapterId, ChapterStatus.PUBLISHED)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Chapter not found");
        }
    }
}
