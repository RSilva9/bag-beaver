package com.sarddo.bag_beaver.model_tests;

import com.sarddo.bag_beaver.model.Inventory;
import com.sarddo.bag_beaver.model.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InventoryTest {
    @Test
    void addItem_whenNotEnoughSpace_throws() {
        Inventory inventory = new Inventory("main", 0.5);
        Item item = new Item("test", "an item", 2.0);

        assertThrows(IllegalStateException.class, () -> inventory.addItem(item));
    }

    @Test
    void addItem_whenEnoughSpace_addsIt() {
        Inventory inventory = new Inventory("main", 15.0);
        Item item = new Item("test", "an item", 2.0);
        inventory.addItem(item);

        assertTrue(inventory.getItems().contains(item));
    }

    @Test
    void removeItem_ifItemIsInInventory_removesIt() {
        Inventory inventory = new Inventory("main", 15.0);
        Item item = new Item("test", "an item", 2.0);
        inventory.addItem(item);

        assertTrue(inventory.getItems().contains(item));
        inventory.removeItem(item);
        assertFalse(inventory.getItems().contains(item));
    }

    @Test
    void getUsedSize_returnsCorrectValue() {
        Inventory inventory = new Inventory("main", 15.0);
        Item item1 = new Item("test", "an item", 2.0);
        Item item2 = new Item("test", "an item", 8.0);
        inventory.addItem(item1);
        inventory.addItem(item2);

        assertEquals(10.0, inventory.getUsedSize());
    }

    @Test
    void getAvailableSize_returnsCorrectValue() {
        Inventory inventory = new Inventory("main", 15.0);
        Item item1 = new Item("test", "an item", 2.0);
        Item item2 = new Item("test", "an item", 8.0);
        inventory.addItem(item1);
        inventory.addItem(item2);

        assertEquals(5.0, inventory.getAvailableSize());
    }

    @Test
    void setCapacity_whenHigherThanUsed_setsIt() {
        Inventory inventory = new Inventory("main", 15.0);
        Item item1 = new Item("test", "an item", 2.0);
        Item item2 = new Item("test", "an item", 8.0);
        inventory.addItem(item1);
        inventory.addItem(item2);

        assertDoesNotThrow(() -> inventory.setCapacity(11.0));
    }

    @Test
    void setCapacity_whenLowerThanUsed_throws() {
        Inventory inventory = new Inventory("main", 15.0);
        Item item1 = new Item("test", "an item", 2.0);
        Item item2 = new Item("test", "an item", 8.0);
        inventory.addItem(item1);
        inventory.addItem(item2);

        assertThrows(IllegalStateException.class, () -> inventory.setCapacity(8.0));
    }
}
