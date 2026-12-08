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

    @Transactional
    public void transferItem(Long giverId, Long getterId, Long itemId) {
        Player giver = playerRepository.findById(giverId)
                .orElseThrow(() -> new EntityNotFoundException("Giver player not found"));
        Player getter = playerRepository.findById(getterId)
                .orElseThrow(() -> new EntityNotFoundException("Getter player not found"));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        inventoryService.moveItem(item, giver.getInventory(), getter.getInventory());
    }

    @Transactional
    public void moveInOrOutOfBag(Long itemId, Long bagId, Boolean into, Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found"));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));
        Item bag = itemRepository.findById(bagId)
                .orElseThrow(() -> new EntityNotFoundException("Bag not found"));

        if(into){
            if (bag.getOwnInventory() == null) {
                throw new IllegalStateException("The selected item is not a bag.");
            }
            if (item.getId().equals(bag.getId())) {
                throw new IllegalStateException("A bag cannot be placed inside itself.");
            }
            if (!player.getInventory().getItems().contains(bag)) {
                throw new EntityNotFoundException("Player does not have the selected bag.");
            }

            inventoryService.moveItem(item, player.getInventory(), bag.getOwnInventory());
        } else {
            inventoryService.moveItem(item, bag.getOwnInventory(), player.getInventory());
        }
    }
}
