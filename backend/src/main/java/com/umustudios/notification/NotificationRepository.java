package com.umustudios.notification;

import com.umustudios.chapter.ChapterStatus;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /** Newest 50. Notifications of chapters that were unpublished again are left out. */
    @EntityGraph(attributePaths = {"story", "chapter"})
    List<Notification> findTop50ByUserIdAndChapter_StatusOrderByCreatedAtDescIdDesc(Long userId, ChapterStatus status);

    long countByUserIdAndReadFalseAndChapter_Status(Long userId, ChapterStatus status);

    @Modifying
    @Query("update Notification n set n.read = true where n.id = :id and n.userId = :userId")
    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    @Modifying
    @Query("update Notification n set n.read = true where n.userId = :userId and n.read = false")
    void markAllRead(@Param("userId") Long userId);
}
