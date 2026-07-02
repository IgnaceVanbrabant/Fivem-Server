package com.fivemserver.rpdemo.repository;

import com.fivemserver.rpdemo.domain.StoreCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreCategoryRepository extends JpaRepository<StoreCategory, Long> {

    Optional<StoreCategory> findBySlug(String slug);

    List<StoreCategory> findAllByOrderBySortOrderAsc();
}
