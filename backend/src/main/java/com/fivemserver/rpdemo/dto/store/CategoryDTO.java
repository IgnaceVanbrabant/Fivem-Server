package com.fivemserver.rpdemo.dto.store;

import com.fivemserver.rpdemo.domain.StoreCategory;

public record CategoryDTO(Long id, String slug, String name, String description, int sortOrder) {
    public static CategoryDTO from(StoreCategory c) {
        return new CategoryDTO(c.getId(), c.getSlug(), c.getName(), c.getDescription(), c.getSortOrder());
    }
}
