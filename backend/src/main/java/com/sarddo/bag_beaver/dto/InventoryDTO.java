package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Inventory;

import java.util.List;

public record InventoryDTO(Long id, String name, Double capacity, Double used, List<ItemDTO> items) {
    public static InventoryDTO from(Inventory inventory) {
        return new InventoryDTO(
                inventory.getId(), inventory.getName(), inventory.getCapacity(), inventory.getUsedSize(),
                inventory.getItems().stream().map(ItemDTO::from).toList()
        );
    }
}
