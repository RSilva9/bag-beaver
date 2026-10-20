package com.sarddo.bag_beaver.service_tests;

import com.sarddo.bag_beaver.model.Campaign;
import com.sarddo.bag_beaver.repository.CampaignRepository;
import com.sarddo.bag_beaver.repository.DroppedItemRepository;
import com.sarddo.bag_beaver.repository.ItemRepository;
import com.sarddo.bag_beaver.repository.PlayerRepository;
import com.sarddo.bag_beaver.service.CampaignService;
import com.sarddo.bag_beaver.service.ItemService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CampaignServiceTest {
    @Mock
    private CampaignRepository campaignRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private DroppedItemRepository droppedItemRepository;

    @InjectMocks
    private ItemService itemService;
    @InjectMocks
    private CampaignService campaignService;

}
