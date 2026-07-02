package com.fivemserver.rpdemo.repository;

import com.fivemserver.rpdemo.domain.StoreItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreItemRepository extends JpaRepository<StoreItem, Long> {

    List<StoreItem> findByActiveTrue();

    List<StoreItem> findByActiveTrueAndCategory_Slug(String categorySlug);

    Optional<StoreItem> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
