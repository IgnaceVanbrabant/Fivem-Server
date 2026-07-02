package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.dto.store.CategoryDTO;
import com.fivemserver.rpdemo.dto.store.StoreItemDTO;
import com.fivemserver.rpdemo.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Public storefront — no authentication required to browse the catalogue. */
@RestController
@RequestMapping("/api/store")
@Tag(name = "Store")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @Operation(summary = "List store categories")
    @GetMapping("/categories")
    public List<CategoryDTO> categories() {
        return storeService.listCategories();
    }

    @Operation(summary = "List active store items (optionally by category slug)")
    @GetMapping("/items")
    public List<StoreItemDTO> items(@RequestParam(name = "category", required = false) String categorySlug) {
        return categorySlug == null || categorySlug.isBlank()
                ? storeService.listItems()
                : storeService.listItemsByCategory(categorySlug);
    }

    @Operation(summary = "Get a single store item by id")
    @GetMapping("/items/{id}")
    public StoreItemDTO item(@PathVariable Long id) {
        return storeService.getItem(id);
    }
}
