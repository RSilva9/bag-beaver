package com.sarddo.bag_beaver.model_tests;

import com.sarddo.bag_beaver.model.Campaign;
import com.sarddo.bag_beaver.model.Inventory;
import com.sarddo.bag_beaver.model.Player;
import com.sarddo.bag_beaver.model.PlayerRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CampaignTest {
    @Test
    void addPlayer_playerAddedAndCampaignSet() {
        Campaign campaign = new Campaign(
                "asdfg",
                "Super campaign",
                "secret");
        Player player = new Player(
                "Frodo",
                new Inventory("main", 15.0),
                PlayerRole.PLAYER);

        campaign.addPlayer(player);

        assertTrue(campaign.getPlayers().contains(player));
        assertEquals(player.getCampaign(), campaign);
    }

    @Test
    void removePlayer_playerRemovedAndCampaignSetToNull() {
        Campaign campaign = new Campaign(
                "asdfg",
                "Super campaign",
                "secret");
        Player player = new Player(
                "Frodo",
                new Inventory("main", 15.0),
                PlayerRole.PLAYER);

        campaign.addPlayer(player);
        campaign.removePlayer(player);

        assertFalse(campaign.getPlayers().contains(player));
        assertNull(player.getCampaign());
    }
}
