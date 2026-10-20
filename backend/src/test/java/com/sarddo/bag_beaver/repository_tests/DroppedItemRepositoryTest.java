package com.sarddo.bag_beaver.repository_tests;

import com.sarddo.bag_beaver.model.Campaign;
import com.sarddo.bag_beaver.model.DroppedItem;
import com.sarddo.bag_beaver.model.Item;
import com.sarddo.bag_beaver.repository.CampaignRepository;
import com.sarddo.bag_beaver.repository.DroppedItemRepository;
import com.sarddo.bag_beaver.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class DroppedItemRepositoryTest {
    @Autowired
    private DroppedItemRepository droppedItemRepository;
    @Autowired
    private CampaignRepository campaignRepository;
    @Autowired
    private ItemRepository itemRepository;

    @Test
    void findByCampaignAndItem_onlyFindsItInItsOwnCampaign() {
        Campaign a = campaignRepository.save(new Campaign("AAA", "Campaign A", "SecretA"));
        campaignRepository.save(new Campaign("BBB", "Campaign B", "SecretB"));
        Item item = itemRepository.save(new Item("Espada", "desc", 1.0));
        droppedItemRepository.save(new DroppedItem(a, item, "nota"));

        assertTrue(droppedItemRepository
                .findByCampaign_CodeAndItem_Id("AAA", item.getId()).isPresent());
        assertTrue(droppedItemRepository
                .findByCampaign_CodeAndItem_Id("BBB", item.getId()).isEmpty());
    }


}
