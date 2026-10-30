package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByOpenid(String openid);
    Optional<User> findByPhone(String phone);
    Optional<User> findByIdCard(String idCard);
    boolean existsByOpenid(String openid);
    boolean existsByPhone(String phone);
    boolean existsByIdCard(String idCard);

    @Query("SELECT u FROM User u WHERE u.status = :status")
    java.util.List<User> findByStatus(@Param("status") Integer status);

    /** 管理员用户列表：按关键字（昵称/手机/真实姓名）+ 状态分页查询 */
    @Query("SELECT u FROM User u WHERE " +
           "(:status IS NULL OR u.status = :status) AND " +
           "(:keyword IS NULL OR u.nickname LIKE %:keyword% OR u.phone LIKE %:keyword% OR u.realName LIKE %:keyword%)")
    Page<User> searchUsers(@Param("keyword") String keyword,
                           @Param("status") Integer status,
                           Pageable pageable);

    /** 按状态分页查询 */
    @Query("SELECT u FROM User u WHERE u.status = :status")
    Page<User> findByStatusPaged(@Param("status") Integer status, Pageable pageable);
}
