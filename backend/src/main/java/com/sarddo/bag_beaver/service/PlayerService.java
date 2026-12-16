package com.sarddo.bag_beaver.service;

import com.sarddo.bag_beaver.dto.PlayerDTO;
import com.sarddo.bag_beaver.model.*;
import com.sarddo.bag_beaver.repository.ItemRepository;
import com.sarddo.bag_beaver.repository.PlayerRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {
    private final PlayerRepository playerRepository;
    private final ItemRepository itemRepository;
    private final CampaignService campaignService;
    private final InventoryService inventoryService;

    public PlayerService(PlayerRepository playerRepository, ItemRepository itemRepository,
                         CampaignService campaignService, InventoryService inventoryService) {
        this.playerRepository = playerRepository;
        this.itemRepository = itemRepository;
        this.campaignService = campaignService;
        this.inventoryService = inventoryService;
    }

    @Transactional
    public PlayerDTO getPlayer(String campaignCode, Long playerId) {
        Player player = playerRepository.findByIdAndCampaignCode(playerId, campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Player not found."));
        return PlayerDTO.from(player);
    }

    @Transactional
    public PlayerDTO getPlayerByName(String campaignCode, String playerName) {
        Player player = playerRepository.findByNameAndCampaignCode(playerName, campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Player not found."));
        return PlayerDTO.from(player);
    }

    @Transactional
    public Player createPlayer(String name, String inventoryName, Double inventoryCapacity, String campaignCode) {
        Inventory inventory = this.inventoryService.createInventory(inventoryName, inventoryCapacity);
        Player player = new Player(name, inventory, PlayerRole.PLAYER);
        playerRepository.save(player);
        campaignService.addPlayerToCampaign(campaignCode , player.getId());

        return player;
    }
}
