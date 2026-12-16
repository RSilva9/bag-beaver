package com.sarddo.bag_beaver.model;


import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private Double size;

    @Column(name = "real_size")
    private Double realSize;

    @ManyToOne
    @JoinColumn(name = "inventory_id")
    private Inventory inventory;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "own_inventory_id")
    private Inventory ownInventory;

    protected Item() {}

    public Item(String name, String description, Double size) {
        this.name = name;
        this.description = description;
        this.size = size;
        this.realSize = size;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getSize() { return size; }
    public Double getRealSize() { return realSize; }
    public Inventory getInventory() { return inventory; }
    public Inventory getOwnInventory() { return ownInventory; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setSize(Double size) { this.size = size; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }
    public void setOwnInventory(Inventory ownInventory) { this.ownInventory = ownInventory; }
}
