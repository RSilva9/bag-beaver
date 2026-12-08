package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Player;
import com.sarddo.bag_beaver.model.PlayerRole;

public record PlayerDTO(Long id, String name, InventoryDTO inventory, PlayerRole playerRole) {
    public static PlayerDTO from(Player p) {
        return new PlayerDTO(p.getId(), p.getName(), InventoryDTO.from(p.getInventory()), p.getPlayerRole());
    }
}
