package com.redwoodrp.api.repository;

import com.redwoodrp.api.domain.StoreItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreItemRepository extends JpaRepository<StoreItem, UUID> {
    List<StoreItem> findByActiveTrueOrderByNameAsc();

    List<StoreItem> findByCategoryAndActiveTrueOrderByNameAsc(String category);
}
