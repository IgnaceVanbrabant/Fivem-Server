package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.domain.StoreCategory;
import com.fivemserver.rpdemo.dto.store.CategoryDTO;
import com.fivemserver.rpdemo.dto.store.StoreItemDTO;
import com.fivemserver.rpdemo.exception.NotFoundException;
import com.fivemserver.rpdemo.repository.StoreCategoryRepository;
import com.fivemserver.rpdemo.repository.StoreItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StoreService {

    private final StoreCategoryRepository categoryRepository;
    private final StoreItemRepository itemRepository;

    public StoreService(StoreCategoryRepository categoryRepository, StoreItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDTO> listCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc().stream()
                .map(CategoryDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StoreItemDTO> listItems() {
        return itemRepository.findByActiveTrue().stream()
                .map(StoreItemDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StoreItemDTO> listItemsByCategory(String categorySlug) {
        StoreCategory category = categoryRepository.findBySlug(categorySlug)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        return itemRepository.findByActiveTrueAndCategory_Slug(category.getSlug()).stream()
                .map(StoreItemDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StoreItemDTO getItem(Long id) {
        return itemRepository.findById(id)
                .filter(com.fivemserver.rpdemo.domain.StoreItem::isActive)
                .map(StoreItemDTO::from)
                .orElseThrow(() -> new NotFoundException("Item not found"));
    }
}
