package com.redwoodrp.api.web;

import com.redwoodrp.api.dto.StoreDtos.CategoryDto;
import com.redwoodrp.api.dto.StoreDtos.StoreItemDto;
import com.redwoodrp.api.service.StoreService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store")
public class StoreController {
    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping("/categories")
    List<CategoryDto> categories() {
        return storeService.categories();
    }

    @GetMapping("/items")
    List<StoreItemDto> items(@RequestParam(required = false) String category) {
        return storeService.items(category);
    }

    @GetMapping("/items/{id}")
    StoreItemDto item(@PathVariable UUID id) {
        return storeService.item(id);
    }
}
