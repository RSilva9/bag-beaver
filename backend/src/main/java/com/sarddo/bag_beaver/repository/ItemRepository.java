package com.sarddo.bag_beaver.repository;

import com.sarddo.bag_beaver.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {
    Optional<Item> findByOwnInventory_Id(Long ownInventoryId);
}
