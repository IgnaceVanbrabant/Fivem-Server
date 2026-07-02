package city.horizonrp.api.repository;

import city.horizonrp.api.domain.StoreItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreItemRepository extends JpaRepository<StoreItem, Long> {

    // Category is join-fetched because StoreItemDto always includes it
    // (open-in-view is disabled, so lazy loading past the service is an error).

    @EntityGraph(attributePaths = "category")
    List<StoreItem> findByActiveTrueOrderByNameAsc();

    @EntityGraph(attributePaths = "category")
    List<StoreItem> findByCategorySlugAndActiveTrueOrderByNameAsc(String categorySlug);

    @EntityGraph(attributePaths = "category")
    Optional<StoreItem> findByIdAndActiveTrue(Long id);
}
