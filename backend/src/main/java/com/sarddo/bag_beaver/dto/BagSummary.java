package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Inventory;

public record BagSummary(Long id, String name, Double availableCapacity) {
    public static BagSummary from(Inventory bagInventory) {
        return new BagSummary(
                bagInventory.getId(),
                bagInventory.getName(),
                bagInventory.getAvailableSize()
            );
    }
}
