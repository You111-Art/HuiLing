package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.InsuranceProduct;
import com.feibaodian.backend.entity.InsuranceProduct.ProductStatus;
import com.feibaodian.backend.entity.InsuranceProduct.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, Long> {

    Page<InsuranceProduct> findByStatus(ProductStatus status, Pageable pageable);

    Page<InsuranceProduct> findByCategoryAndStatus(Category category, ProductStatus status, Pageable pageable);
}