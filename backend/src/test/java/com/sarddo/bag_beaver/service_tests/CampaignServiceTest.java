package com.sarddo.bag_beaver.service_tests;

import com.sarddo.bag_beaver.repository.CampaignRepository;
import com.sarddo.bag_beaver.repository.FreeItemRepository;
import com.sarddo.bag_beaver.repository.ItemRepository;
import com.sarddo.bag_beaver.repository.PlayerRepository;
import com.sarddo.bag_beaver.service.CampaignService;
import com.sarddo.bag_beaver.service.ItemService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CampaignServiceTest {
    @Mock
    private CampaignRepository campaignRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private FreeItemRepository freeItemRepository;

    @InjectMocks
    private ItemService itemService;
    @InjectMocks
    private CampaignService campaignService;

}
