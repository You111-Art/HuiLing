package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.ExpressTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpressTrackRepository extends JpaRepository<ExpressTrack, Long> {
    
    /**
     * 根据包裹ID查找跟踪记录
     */
    @Query("SELECT t FROM ExpressTrack t WHERE t.packageId = :packageId ORDER BY t.trackTime DESC")
    List<ExpressTrack> findByPackageIdOrderByTrackTimeDesc(@Param("packageId") Long packageId);
    
    /**
     * 根据快递单号查找跟踪记录
     */
    @Query("SELECT t FROM ExpressTrack t WHERE t.trackingNumber = :trackingNumber ORDER BY t.trackTime DESC")
    List<ExpressTrack> findByTrackingNumberOrderByTrackTimeDesc(@Param("trackingNumber") String trackingNumber);
    
    /**
     * 获取包裹的最新跟踪记录
     */
    @Query("SELECT t FROM ExpressTrack t WHERE t.packageId = :packageId ORDER BY t.trackTime DESC")
    List<ExpressTrack> findLatestByPackageId(@Param("packageId") Long packageId);
}
