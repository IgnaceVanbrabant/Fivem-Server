package city.horizonrp.api.web;

import city.horizonrp.api.dto.StoreDtos.CategoryDto;
import city.horizonrp.api.dto.StoreDtos.StoreItemDto;
import city.horizonrp.api.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store")
@Tag(name = "Store", description = "Public store catalog")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping("/categories")
    @Operation(summary = "All store categories")
    public List<CategoryDto> categories() {
        return storeService.listCategories().stream().map(CategoryDto::from).toList();
    }

    @GetMapping("/items")
    @Operation(summary = "All active store items")
    public List<StoreItemDto> items() {
        return storeService.listActiveItems().stream().map(StoreItemDto::from).toList();
    }

    @GetMapping("/categories/{slug}/items")
    @Operation(summary = "Active items in one category")
    public List<StoreItemDto> itemsByCategory(@PathVariable String slug) {
        return storeService.listActiveItemsByCategory(slug).stream().map(StoreItemDto::from).toList();
    }

    @GetMapping("/items/{id}")
    @Operation(summary = "Single store item")
    public StoreItemDto item(@PathVariable long id) {
        return StoreItemDto.from(storeService.getActiveItem(id));
    }
}
