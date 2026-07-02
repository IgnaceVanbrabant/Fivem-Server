package city.horizonrp.api.repository;

import city.horizonrp.api.domain.StoreCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreCategoryRepository extends JpaRepository<StoreCategory, Long> {

    Optional<StoreCategory> findBySlug(String slug);

    List<StoreCategory> findAllByOrderBySortOrderAsc();
}
