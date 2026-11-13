package com.feibaodian.backend.entity;
import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;
@Data @Entity @Table(name="notifications")
public class Notification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long userId;
 @Column(nullable=false, unique=true, length=128) private String eventId;
 @Column(nullable=false, length=200) private String title;
 @Column(nullable=false, length=4000) private String content;
 @Column(nullable=false, length=128) private String businessId;
 private LocalDateTime readAt;
 @Column(nullable=false) private LocalDateTime createdAt = LocalDateTime.now();
}
