package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.AdminUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByPhone(String phone);

    Optional<AdminUser> findByUsername(String username);

    boolean existsByPhone(String phone);

    long countByStatus(AdminUser.Status status);

    /** 管理员列表（支持关键字搜索） */
    @Query("SELECT a FROM AdminUser a WHERE " +
           "(:keyword IS NULL OR a.username LIKE %:keyword% OR a.phone LIKE %:keyword% OR a.nickname LIKE %:keyword% OR a.realName LIKE %:keyword%) AND " +
           "(:status IS NULL OR CAST(a.status AS string) = :status)")
    Page<AdminUser> search(@Param("keyword") String keyword,
                           @Param("status") String status,
                           Pageable pageable);
}
