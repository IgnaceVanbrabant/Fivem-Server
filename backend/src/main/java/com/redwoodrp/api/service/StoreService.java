package com.redwoodrp.api.service;

import com.redwoodrp.api.domain.StoreItem;
import com.redwoodrp.api.dto.StoreDtos.CategoryDto;
import com.redwoodrp.api.dto.StoreDtos.StoreItemDto;
import com.redwoodrp.api.repository.StoreCategoryRepository;
import com.redwoodrp.api.repository.StoreItemRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreService {
    private final StoreCategoryRepository categoryRepository;
    private final StoreItemRepository itemRepository;
    private final DtoMapper mapper;

    public StoreService(StoreCategoryRepository categoryRepository, StoreItemRepository itemRepository, DtoMapper mapper) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> categories() {
        return categoryRepository.findAll().stream().map(mapper::toCategoryDto).toList();
    }

    @Transactional(readOnly = true)
    public List<StoreItemDto> items(String category) {
        List<StoreItem> items = category == null || category.isBlank()
                ? itemRepository.findByActiveTrueOrderByNameAsc()
                : itemRepository.findByCategoryAndActiveTrueOrderByNameAsc(category);
        return items.stream().map(mapper::toStoreItemDto).toList();
    }

    @Transactional(readOnly = true)
    public StoreItemDto item(UUID id) {
        StoreItem item = itemRepository.findById(id)
                .filter(StoreItem::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Store item not found"));
        return mapper.toStoreItemDto(item);
    }
}
