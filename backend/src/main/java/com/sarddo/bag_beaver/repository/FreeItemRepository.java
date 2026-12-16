package com.sarddo.bag_beaver.repository;

import com.sarddo.bag_beaver.model.FreeItem;
import com.sarddo.bag_beaver.model.FreeItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FreeItemRepository extends JpaRepository<FreeItem, Long> {
    Optional<FreeItem> findByCampaign_CodeAndItem_Id(String campaignCode, Long itemId);
    Optional<FreeItem> findByItem_Id(Long itemId);
}