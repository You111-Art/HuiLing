package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "news")
public class News {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String summary;
    
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    @Convert(converter = SupplementBlock.JsonColumn.class)
    @Column(columnDefinition = "LONGTEXT")
    private List<SupplementBlock> supplement;
    
    @Column(length = 500)
    private String image;
    
    @ElementCollection
    @CollectionTable(name = "news_images", joinColumns = @JoinColumn(name = "news_id"))
    @Column(name = "image_url")
    private List<String> images;
    
    @Column(nullable = false, length = 50)
    private String category;
    
    @Column(length = 50)
    private String author;
    
    @Column(length = 100)
    private String source;
    
    @ElementCollection
    @CollectionTable(name = "news_tags", joinColumns = @JoinColumn(name = "news_id"))
    @Column(name = "tag")
    private List<String> tags;
    
    @Enumerated(EnumType.STRING)
    private NewsStatus status = NewsStatus.DRAFT;
    
    @Column
    private Boolean important = false;
    
    @Column(name = "view_count")
    private Integer viewCount = 0;
    
    @Column(name = "like_count")
    private Integer likeCount = 0;
    
    @Column(name = "comment_count")
    private Integer commentCount = 0;
    
    @Column(name = "publish_time")
    private LocalDateTime publishTime;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum NewsStatus {
        DRAFT, PUBLISHED, ARCHIVED
    }
}
