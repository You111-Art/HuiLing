package com.feibaodian.backend.repository;
import com.feibaodian.backend.entity.Notification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.Optional;
public interface NotificationRepository extends JpaRepository<Notification,Long> {
 Page<Notification> findByUserIdOrderByCreatedAtDescIdDesc(Long userId, Pageable pageable);
 Optional<Notification> findByIdAndUserId(Long id, Long userId);
 boolean existsByEventId(String eventId);
 long countByUserIdAndReadAtIsNull(Long userId);
 @Modifying @Query("update Notification n set n.readAt = CURRENT_TIMESTAMP where n.id = :id and n.userId = :userId and n.readAt is null")
 int markRead(@org.springframework.data.repository.query.Param("id") Long id, @org.springframework.data.repository.query.Param("userId") Long userId);
}
