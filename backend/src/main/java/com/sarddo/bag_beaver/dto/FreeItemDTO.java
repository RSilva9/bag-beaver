package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.FreeItem;

public record FreeItemDTO(ItemDTO item, String note) {
    public static FreeItemDTO from(FreeItem freeItem) {
        return new FreeItemDTO(
                ItemDTO.from(freeItem.getItem()), freeItem.getNote()
        );
    }
}
