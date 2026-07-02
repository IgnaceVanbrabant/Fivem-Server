package city.horizonrp.api.dto;

import city.horizonrp.api.domain.StoreCategory;
import city.horizonrp.api.domain.StoreItem;

public final class StoreDtos {

    private StoreDtos() {}

    public record CategoryDto(Long id, String slug, String name, String description, int sortOrder) {

        public static CategoryDto from(StoreCategory c) {
            return new CategoryDto(c.getId(), c.getSlug(), c.getName(), c.getDescription(), c.getSortOrder());
        }
    }

    public record StoreItemDto(
            Long id,
            String slug,
            String name,
            String description,
            String itemType,
            long priceCents,
            String imageUrl,
            Integer billingPeriodDays,
            String categorySlug,
            String categoryName
    ) {
        public static StoreItemDto from(StoreItem i) {
            return new StoreItemDto(
                    i.getId(), i.getSlug(), i.getName(), i.getDescription(),
                    i.getItemType().name(), i.getPriceCents(), i.getImageUrl(),
                    i.getBillingPeriodDays(),
                    i.getCategory().getSlug(), i.getCategory().getName());
        }
    }
}
