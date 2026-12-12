package com.sarddo.bag_beaver.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "inventories")
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "inventory")
    private List<Item> items = new ArrayList<>();

    private String name;

    private Double capacity;

    protected Inventory() {}

    public Inventory(String name, Double capacity) {
        this.name = name;
        this.capacity = capacity;
    }

    public Long getId() { return id; }
    public List<Item> getItems() { return items; }
    public String getName() { return name; }
    public Double getCapacity() { return capacity; }
    public Boolean hasEnoughCapacity(Double incomingSize) {
        return this.getAvailableSize() >= incomingSize;
    }

    public Double getUsedSize() {
        return this.getItems().stream()
                .mapToDouble(Item::getSize)
                .sum();
    }

    public Double getAvailableSize() {
        return this.capacity - this.getUsedSize();
    }

    public List<Inventory> getBags() {
        return this.items.stream().map(Item::getOwnInventory)
                .filter(Objects::nonNull).toList();
    }

    public void addItem(Item item) {
        if(!hasEnoughCapacity(item.getSize())){
            throw new IllegalStateException("Not enough space in inventory.");
        }
        this.items.add(item);
        item.setInventory(this);
    }
    public void setCapacity(Double capacity) {
        if(capacity < this.getUsedSize()) {
            throw new IllegalStateException("Capacity cannot be lower than currently used size.");
        }
        this.capacity = capacity;
    }
    public void removeItem(Item item) {
        this.items.remove(item);
        item.setInventory(null);
    }
    public void setName(String name) { this.name = name; }
}
