package city.horizonrp.api.service;

import city.horizonrp.api.domain.StoreCategory;
import city.horizonrp.api.domain.StoreItem;
import city.horizonrp.api.repository.StoreCategoryRepository;
import city.horizonrp.api.repository.StoreItemRepository;
import city.horizonrp.api.service.exception.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreService {

    private final StoreCategoryRepository categoryRepository;
    private final StoreItemRepository itemRepository;

    public StoreService(StoreCategoryRepository categoryRepository, StoreItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public List<StoreCategory> listCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public StoreCategory getCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Category not found."));
    }

    @Transactional(readOnly = true)
    public List<StoreItem> listActiveItems() {
        return itemRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<StoreItem> listActiveItemsByCategory(String categorySlug) {
        // 404 for unknown categories rather than silently returning [].
        getCategoryBySlug(categorySlug);
        return itemRepository.findByCategorySlugAndActiveTrueOrderByNameAsc(categorySlug);
    }

    @Transactional(readOnly = true)
    public StoreItem getActiveItem(long id) {
        return itemRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Store item not found."));
    }
}
