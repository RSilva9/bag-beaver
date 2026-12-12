package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Player;

import java.util.List;

public record PlayerSummary(Long id, String name, Long inventoryId, Double availableCapacity, List<BagSummary> bags) {
    public static PlayerSummary from(Player player) {
        return new PlayerSummary(
                player.getId(), player.getName(), player.getInventory().getId(),
                player.getInventory().getAvailableSize(),
                player.getInventory().getBags().stream().map(BagSummary::from).toList()
        );
    }
}
