package com.sarddo.bag_beaver.service;

import com.sarddo.bag_beaver.model.FreeItem;
import com.sarddo.bag_beaver.model.Inventory;
import com.sarddo.bag_beaver.model.Item;
import com.sarddo.bag_beaver.model.ItemEquipStatus;
import com.sarddo.bag_beaver.repository.FreeItemRepository;
import com.sarddo.bag_beaver.repository.InventoryRepository;
import com.sarddo.bag_beaver.repository.ItemRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final InventoryRepository inventoryRepository;
    private final FreeItemRepository freeItemRepository;

    public ItemService(ItemRepository itemRepository, InventoryRepository inventoryRepository,
                       FreeItemRepository freeItemRepository) {
        this.itemRepository = itemRepository;
        this.inventoryRepository = inventoryRepository;
        this.freeItemRepository = freeItemRepository;
    }

    public Item createItem(String name, String description, Double size) {
        Item item = new Item(name, description, size);
        itemRepository.save(item);
        return item;
    }

    public Item createBag(String name, String description, Double size, Double bagCapacity) {
        Item item = new Item(name, description, size);
        item.setOwnInventory(new Inventory(name, bagCapacity));
        itemRepository.save(item);
        return item;
    }

    @Transactional
    public void deleteItem(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));
        if (item.getInventory() != null) {
            item.getInventory().removeItem(item);
        }

        Optional<FreeItem> freeItem = freeItemRepository.findByItem_Id(itemId);

        freeItem.ifPresent(freeItemRepository::delete);
        itemRepository.delete(item);
    }

    @Transactional
    public void changeItemSize(Long itemId, Double size) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));
        Optional<Inventory> inventoryThatHasItem = inventoryRepository.findByItems_id(itemId);
        if(inventoryThatHasItem.isPresent()) {
            if(size > item.getSize()) {
                if(inventoryThatHasItem.get().hasEnoughCapacity(size - item.getSize())){
                    item.setSize(size);
                } else {
                    throw new IllegalStateException("Not enough space in inventory");
                }
            } else {
                item.setSize(size);
            }
        } else {
            item.setSize(size);
        }
    }

    @Transactional
    public void changeItemEquipStatus(Long itemId, ItemEquipStatus status) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        switch(status) {
            case EQUIPPED -> changeItemSize(itemId, 0.0);
            case UNEQUIPPED -> changeItemSize(itemId, item.getRealSize());
            case HOLSTERED -> changeItemSize(itemId, 1.0);
        }
    }

    @Transactional
    public void changeItemName(Long itemId, String name) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));
        item.setName(name);
    }

    @Transactional
    public void changeItemDescription(Long itemId, String description) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));
        item.setDescription(description);
    }
}
