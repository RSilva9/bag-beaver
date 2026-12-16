package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Player;

import java.util.List;
import java.util.Objects;

public record PlayerSummary(Long id, String name, Long inventoryId, Double availableCapacity, List<BagSummary> bags) {
    public static PlayerSummary from(Player player) {
        return new PlayerSummary(
                player.getId(), player.getName(), player.getInventory().getId(),
                player.getInventory().getAvailableSize(),
                player.getInventory().getBags().stream().map(BagSummary::from).toList()
        );
    }

    public static PlayerSummary from(PlayerDTO player) {
        return new PlayerSummary(
                player.id(), player.name(), player.inventory().id(),
                player.inventory().capacity() - player.inventory().used(),
                player.inventory().items().stream()
                        .map(ItemDTO::bag)
                        .filter(Objects::nonNull)
                        .map(BagSummary::from)
                        .toList()
        );
    }
}
