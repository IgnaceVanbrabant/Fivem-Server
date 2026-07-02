package city.horizonrp.api.repository;

import city.horizonrp.api.domain.StoreItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreItemRepository extends JpaRepository<StoreItem, Long> {

    List<StoreItem> findByActiveTrueOrderByNameAsc();

    List<StoreItem> findByCategorySlugAndActiveTrueOrderByNameAsc(String categorySlug);

    Optional<StoreItem> findByIdAndActiveTrue(Long id);
}
