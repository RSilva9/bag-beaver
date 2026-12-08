package com.sarddo.bag_beaver.service;

import com.sarddo.bag_beaver.dto.*;
import com.sarddo.bag_beaver.model.*;
import com.sarddo.bag_beaver.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CampaignService {
    private final CampaignRepository campaignRepository;
    private final PlayerRepository playerRepository;
    private final ItemRepository itemRepository;
    private final DroppedItemRepository droppedItemRepository;
    private final InventoryRepository inventoryRepository;
    private final ItemService itemService;
    private final InventoryService inventoryService;

    public CampaignService(CampaignRepository campaignRepository, PlayerRepository playerRepository,
                           ItemRepository itemRepository, DroppedItemRepository droppedItemRepository,
                           InventoryRepository inventoryRepository, ItemService itemService,
                           InventoryService inventoryService){
        this.campaignRepository = campaignRepository;
        this.playerRepository = playerRepository;
        this.itemRepository = itemRepository;
        this.inventoryRepository = inventoryRepository;
        this.droppedItemRepository = droppedItemRepository;
        this.itemService = itemService;
        this.inventoryService = inventoryService;
    }

    public Campaign getCampaignByCode(String campaignCode) {
        return campaignRepository.findById(campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Campaign not found"));
    }

    @Transactional
    public DMCampaignData getDMCampaignData(String campaignCode) {
        Campaign campaign = this.getCampaignByCode(campaignCode);
        return DMCampaignData.from(campaign);
    }

    public List<CampaignSummary> getCampaigns() {
        return campaignRepository.findAll().stream()
                .map(CampaignSummary::from)
                .toList();
    }

    public Boolean validateDmSecret(String campaignCode, String dmSecret) {
        Campaign campaign = campaignRepository.findById(campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Campaign not found"));
        return campaign.getDmSecret().equals(dmSecret);
    }

    public Campaign createCampaign(String name, String dmSecret) {
        String newCode;
        do {
            newCode = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        }
        while(campaignRepository.existsById(newCode));

        Campaign campaign = new Campaign(newCode, name, dmSecret);
        campaignRepository.save(campaign);
        return campaign;
    }

    private Player findRootOwner(Inventory inventory) {
        while (inventory != null) {
            Optional<Player> owner = playerRepository.findByInventory_Id(inventory.getId());
            if (owner.isPresent()) return owner.get();

            inventory = itemRepository.findByOwnInventory_Id(inventory.getId())
                    .map(Item::getInventory)
                    .orElse(null);
        }
        throw new EntityNotFoundException("Owner not found");
    }

    public Player getItemOwner(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));
        return findRootOwner(item.getInventory());
    }

    public Player getInventoryOwner(Long inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found"));
        return findRootOwner(inventory);
    }

    @Transactional
    public void addPlayerToCampaign(String campaignCode, Long playerId) {
        Campaign campaign = campaignRepository.findById(campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Campaign not found"));
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found"));
        campaign.addPlayer(player);
    }

    @Transactional
    public void removePlayerFromCampaign(String campaignCode, Long playerId) {
        Campaign campaign = campaignRepository.findById(campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Campaign not found"));
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found"));
        campaign.removePlayer(player);
        player.setCampaign(null);
    }

    @Transactional
    public void deletePlayer(Long playerId){
        playerRepository.deleteById(playerId);
    }

    @Transactional
    public void grantItemToPlayer(String itemName, String itemDescription, Double itemSize, Double bagCapacity,
                                  Long playerId){
        Item item = (bagCapacity == null)
                ? itemService.createItem(itemName, itemDescription, itemSize)
                : itemService.createBag(itemName, itemDescription, itemSize, bagCapacity);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found"));
        inventoryService.addItemToInventory(item.getId(), player.getInventory().getId());
    }

    @Transactional
    public void dropItem(String campaignCode, Long playerId, Long itemId, String note) {
        Campaign campaign = campaignRepository.findById(campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Campaign not found"));
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found"));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        if(!getItemOwner(itemId).getId().equals(playerId)){
            throw new EntityNotFoundException("Player does not own the item");
        }
        droppedItemRepository.save(new DroppedItem(campaign, item, note));
        item.getInventory().removeItem(item);
    }

    @Transactional
    public void pickUpItem(String campaignCode, Long playerId, Long itemId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found"));
        DroppedItem droppedItem = droppedItemRepository.findByCampaign_CodeAndItem_Id(campaignCode, itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        player.getInventory().addItem(droppedItem.getItem());
        droppedItemRepository.delete(droppedItem);
    }

    @Transactional
    public List<PlayerSummary> getPartyStatus(String campaignCode) {
        Campaign campaign = campaignRepository.findById(campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Campaign not found"));
        return campaign.getPlayers().stream()
                .filter(p -> p.getPlayerRole() != PlayerRole.DM)
                .map(p -> new PlayerSummary(p.getId(), p.getName(), p.getInventory().getUsedSize(), p.getInventory().getCapacity()))
                .collect(Collectors.toList());
    }

    @Transactional
    public List<DroppedItemDTO> getDroppedItems(String campaignCode) {
        Campaign campaign = campaignRepository.findById(campaignCode)
                .orElseThrow(() -> new EntityNotFoundException("Campaign not found"));
        return campaign.getDroppedItems().stream()
                .map(DroppedItemDTO::from)
                .toList();
    }

    @Transactional
    @ReadOnlyProperty
    public List<PlayerDTO> getPlayerDTOs(String campaignCode) {
        return getCampaignByCode(campaignCode).getPlayers().stream()
                .map(PlayerDTO::from)
                .toList();
    }
}
