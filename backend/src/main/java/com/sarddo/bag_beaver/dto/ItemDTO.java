package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Item;

public record ItemDTO(Long id, String name, String description, Double size, Double realSize, InventoryDTO bag) {
    public static ItemDTO from(Item item) {
        return new ItemDTO(
                item.getId(), item.getName(), item.getDescription(), item.getSize(), item.getRealSize(),
                item.getOwnInventory() == null ? null : InventoryDTO.from(item.getOwnInventory())
        );
    }
}
