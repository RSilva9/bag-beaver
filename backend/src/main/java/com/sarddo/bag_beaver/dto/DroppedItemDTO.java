package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.DroppedItem;

public record DroppedItemDTO(ItemDTO item, String note) {
    public static DroppedItemDTO from(DroppedItem droppedItem) {
        return new DroppedItemDTO(
                ItemDTO.from(droppedItem.getItem()), droppedItem.getNote()
        );
    }
}
