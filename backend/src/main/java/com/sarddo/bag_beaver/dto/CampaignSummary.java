package com.sarddo.bag_beaver.dto;

import com.sarddo.bag_beaver.model.Campaign;

public record CampaignSummary(String code, String name) {
    static public CampaignSummary from(Campaign campaign) {
        return new CampaignSummary(
                campaign.getCode(), campaign.getName()
        );
    }
}
