package com.redwoodrp.api.repository;

import com.redwoodrp.api.domain.StoreCategory;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreCategoryRepository extends JpaRepository<StoreCategory, UUID> {
    Optional<StoreCategory> findBySlug(String slug);
}
