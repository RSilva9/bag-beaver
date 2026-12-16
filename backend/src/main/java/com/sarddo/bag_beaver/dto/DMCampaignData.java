package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Campaign;
import com.sarddo.bag_beaver.model.PlayerRole;

import java.util.List;

public record DMCampaignData(CampaignSummary campaignSummary, List<PlayerDTO> players, List<FreeItemDTO> freeItems,
                String dmSecret) {
    static public DMCampaignData from(Campaign campaign) {
        return new DMCampaignData(
                CampaignSummary.from(campaign),
                campaign.getPlayers().stream().filter(p -> p.getPlayerRole() != PlayerRole.DM)
                        .map(PlayerDTO::from).toList(),
                campaign.getFreeItems().stream().map(FreeItemDTO::from).toList(),
                campaign.getDmSecret()
        );
    }
}
