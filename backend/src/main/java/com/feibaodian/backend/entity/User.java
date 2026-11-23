package com.feibaodian.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 100)
    private String openid;
    
    @Column(unique = true, length = 100)
    private String unionid;
    
    @Column(length = 50)
    private String nickname;
    
    @Column(length = 500)
    private String avatar;
    
    @Column
    private Integer gender; // 0-未知，1-男，2-女
    
    @Column(length = 20, unique = true)
    private String phone;
    
    @Column(length = 100)
    private String email;
    
    @Column(name = "real_name", length = 50)
    private String realName;
    
    @JsonIgnore
    @Column(name = "id_card", length = 20)
    private String idCard;
    
    @Column(length = 200)
    private String address;
    
    @Column(length = 50)
    private String city;
    
    @Column(length = 50)
    private String province;
    
    @Column(length = 50)
    private String country;
    
    @Column(length = 10)
    private String language = "zh_CN";
    
    @Column
    private Integer status = 1; // 0-禁用，1-正常
    
    @Column
    private Integer points = 0;
    
    @Column
    private Integer level = 1;
    
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    
    @Column(name = "login_count")
    private Integer loginCount = 0;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
