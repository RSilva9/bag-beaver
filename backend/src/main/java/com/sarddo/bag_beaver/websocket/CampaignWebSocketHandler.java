package com.sarddo.bag_beaver.websocket;

import com.sarddo.bag_beaver.dto.*;
import com.sarddo.bag_beaver.model.*;
import com.sarddo.bag_beaver.service.CampaignService;
import com.sarddo.bag_beaver.service.InventoryService;
import com.sarddo.bag_beaver.service.ItemService;
import com.sarddo.bag_beaver.service.PlayerService;
import jakarta.persistence.EntityNotFoundException;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CampaignWebSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<WebSocketSession, Connection> connections;
    private final Map<String, Connection> sessions = new ConcurrentHashMap<>();
    private final CampaignService campaignService;
    private final PlayerService playerService;
    private final ItemService itemService;
    private final InventoryService inventoryService;
    private final CampaignBroadcaster broadcaster;

    public CampaignWebSocketHandler(CampaignService campaignService,
                                    PlayerService playerService,
                                    ItemService itemService,
                                    InventoryService inventoryService,
                                    CampaignBroadcaster broadcaster) {

        this.campaignService = campaignService;
        this.playerService = playerService;
        this.itemService = itemService;
        this.inventoryService = inventoryService;
        this.broadcaster = broadcaster;
        this.connections = broadcaster.getConnections();
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    @Override
    public void afterConnectionEstablished(@NonNull  WebSocketSession session) {
        System.out.println("Connection established! Session:" + session);
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws Exception {
        try {
            JsonNode root = objectMapper.readTree(message.getPayload());
            String type = root.get("type").asString();

            switch(type) {
                case "CREATE_CAMPAIGN" -> {
                    String name = root.get("campaignName").asString();
                    String dmSecret = root.get("dmSecret").asString();

                    handleCreateCampaign(session, name, dmSecret);
                }
                case "GET_CAMPAIGNS" -> handleGetCampaigns(session);
                case "JOIN_CAMPAIGN" -> {
                    String playerName = root.get("playerName").asString();
                    String campaignCode = root.get("campaignCode").asString();

                    handleJoinCampaign(session, campaignCode, playerName);
                }
                case "JOIN_CAMPAIGN_AS_DM" -> {
                    String dmSecret = root.get("dmSecret").asString();
                    String campaignCode = root.get("campaignCode").asString();

                    handleJoinCampaignAsDM(session, campaignCode, dmSecret);
                }
                case "RESUME_SESSION" -> {
                    String token = root.get("token").asString();

                    handleResumeSession(session, token);
                }
                case "ADD_PLAYER_TO_CAMPAIGN" -> requireDM(session, ()-> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long playerId = root.get("playerId").asLong();

                    handleAddPlayerToCampaign(campaignCode, playerId);
                });
                case "REMOVE_PLAYER_FROM_CAMPAIGN" -> requireDM(session, ()-> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long playerId = root.get("playerId").asLong();

                    handleRemovePlayerFromCampaign(campaignCode, playerId);
                });
                case "DELETE_PLAYER" -> requireDM(session, ()-> {
                    Long playerId = root.get("playerId").asLong();

                    handleDeletePlayer(session, playerId);
                });
                case "DROP_ITEM" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long playerId = root.get("playerId").asLong();
                    Long itemId = root.get("itemId").asLong();
                    String note = root.get("note").asString();

                    handleDropItem(campaignCode, playerId, itemId, note);
                }
                case "PICK_UP_ITEM" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long playerId = root.get("playerId").asLong();
                    Long inventoryId = root.get("inventoryId").asLong();
                    Long itemId = root.get("itemId").asLong();

                    handlePickUpItem(campaignCode, playerId, inventoryId, itemId);
                });
                case "CREATE_PLAYER" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    String playerName = root.get("playerName").asString();
                    Double inventoryCapacity = root.get("inventoryCapacity").asDouble();

                    handleCreatePlayer(campaignCode, playerName, inventoryCapacity);
                });
                case "TRANSFER_ITEM" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long giverId = root.get("giverId").asLong();
                    Long getterId = root.get("getterId").asLong();
                    Long itemId = root.get("itemId").asLong();

                    handleTransferItem(campaignCode, giverId, getterId, itemId);
                }
                case "CREATE_ITEM" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    String itemName = root.get("itemName").asString();
                    String itemDescription = root.get("itemDescription").asString();
                    Double itemSize = root.get("itemSize").asDouble();
                    Double bagCapacity = root.hasNonNull("bagCapacity") ? root.get("bagCapacity").asDouble() : null;
                    Long inventoryId = root.hasNonNull("inventoryId") ? root.get("inventoryId").asLong() : null;

                    handleCreateItem(campaignCode, itemName, itemDescription, itemSize, bagCapacity, inventoryId);
                });
                case "DELETE_ITEM" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();

                    handleDeleteItem(campaignCode, itemId);
                });
                case "CHANGE_ITEM_EQUIP_STATUS" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();
                    ItemEquipStatus status = ItemEquipStatus.valueOf(root.get("status").asString());

                    handleChangeItemEquipStatus(campaignCode, itemId, status);
                }
                case "CHANGE_ITEM_SIZE" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();
                    Double itemSize = root.get("itemSize").asDouble();

                    handleChangeItemSize(campaignCode, itemId, itemSize);
                }
                case "CHANGE_ITEM_INFO" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();
                    String itemName = root.get("itemName").asString();
                    String itemDescription = root.get("itemDescription").asString();

                    if(!Objects.equals(itemName, "")) {
                        handleChangeItemName(campaignCode, itemId, itemName);
                    }

                    if(!Objects.equals(itemDescription, "")) {
                        handleChangeItemDescription(campaignCode, itemId, itemDescription);
                    }
                }
                case "DISCARD_ITEM" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();
                    Long ownerId = root.get("ownerId").asLong();

                    handleDiscardItem(campaignCode, itemId, ownerId);
                }
                case "CHANGE_INVENTORY_CAPACITY" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long inventoryId = root.get("inventoryId").asLong();
                    Double capacity = root.get("capacity").asDouble();

                    handleChangeInventoryCapacity(campaignCode, inventoryId, capacity);
                }
                default -> broadcaster.sendError(session, "Unknown message type: " + type);
            }
        } catch (EntityNotFoundException | IllegalStateException e) {
            broadcaster.sendError(session, e.getMessage());
        } catch (Exception e) {
            broadcaster.sendError(session, "Unexpected error.");
        }
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        System.out.println("Connection closed! Session:" + session);
        connections.remove(session);
    }

    private void requireDM(WebSocketSession session, Runnable action) {
        Connection conn = connections.get(session);

        if(conn == null) {
            broadcaster.sendError(session, "You haven't joined any campaign.");
            return;
        }

        if(!conn.role().equals(PlayerRole.DM)) {
            broadcaster.sendError(session, "ACCESS DENIED: You need DM privileges");
            return;
        }

        action.run();
    }

    private void replaceOldSession(Optional<WebSocketSession> old, WebSocketSession current) {
        old.filter(s -> s != current).ifPresent(s -> {
            connections.remove(s);
            try {
                s.close();
            } catch (IOException e) {
                System.out.println("Couldn't close session");
            }
        });
    }

    // Campaign Handlers
    private void handleCreateCampaign(WebSocketSession session, String name, String dmSecret) {
        campaignService.createCampaign(name, dmSecret);
        this.handleGetCampaigns(session);
    }

    private void handleGetCampaigns(WebSocketSession session) {
        List<CampaignSummary> campaigns = campaignService.getCampaigns();

        Map<String, Object> message = Map.of(
                "type", "CAMPAIGN_LIST",
                "campaigns", campaigns
        );
        broadcaster.sendJson(session, message);
    }

    private void handleJoinCampaign(WebSocketSession session, String campaignCode, String playerName) {
        PlayerDTO player = playerService.getPlayerByName(campaignCode, playerName);
        replaceOldSession(broadcaster.findSessionByPlayerId(campaignCode, player.id()), session);

        Connection connection = new Connection(
                campaignCode,
                player.id(),
                PlayerRole.PLAYER
        );

        String token = generateToken();

        connections.put(session, connection);
        sessions.put(token, connection);

        broadcaster.sendJson(session, Map.of(
                "type", "CAMPAIGN_JOINED",
                "player", player,
                "token", token,
                "campaignCode", campaignCode
        ));
        broadcaster.broadcastPlayerList(campaignCode, this.campaignService);
    }

    private void handleJoinCampaignAsDM(WebSocketSession session, String campaignCode, String dmSecret) {
        Boolean isValid = campaignService.validateDmSecret(campaignCode, dmSecret);
        if(!isValid) {
            broadcaster.sendError(session, "ACCESS DENIED: Incorrect DM secret");
            return;
        }

        DMCampaignData data = campaignService.getDMCampaignData(campaignCode);
        replaceOldSession(broadcaster.findDmSession(campaignCode), session);

        Connection connection = new Connection(
                campaignCode,
                null,
                PlayerRole.DM
        );

        String token = generateToken();

        connections.put(session, connection);
        sessions.put(token, connection);

        Map<String, Object> message = Map.of(
                "type", "CAMPAIGN_JOINED_AS_DM",
                "campaign", data,
                "token", token
        );
        broadcaster.sendJson(session, message);
    }

    private void handleResumeSession(WebSocketSession session, String token) {
        Connection connection = sessions.get(token);

        if(connection == null) {
            broadcaster.sendError(session, "Invalid or expired session.");
            broadcaster.sendJson(session, Map.of(
                    "type", "INVALID_SESSION"
            ));
            return;
        }

        if(connection.role() == PlayerRole.PLAYER) {
            replaceOldSession(
                    broadcaster.findSessionByPlayerId(
                            connection.campaignCode(),
                            connection.playerId()
                    ),
                    session
            );
        } else {
            replaceOldSession(
                    broadcaster.findDmSession(connection.campaignCode()),
                    session
            );
        }

        connections.put(session, connection);

        if(connection.role() == PlayerRole.PLAYER) {
            PlayerDTO player = playerService.getPlayer(connection.campaignCode(), connection.playerId());

            broadcaster.sendJson(session, Map.of(
                    "type", "SESSION_RESUMED",
                    "role", "PLAYER",
                    "player", player,
                    "campaignCode", connection.campaignCode()
            ));

            broadcaster.broadcastPlayerList(
                    connection.campaignCode(), campaignService
            );
        } else {
            DMCampaignData data = campaignService.getDMCampaignData(connection.campaignCode());

            broadcaster.sendJson(session, Map.of(
                    "type", "SESSION_RESUMED",
                    "role", "DM",
                    "campaign", data
            ));
        }
    }

    private void handleAddPlayerToCampaign(String campaignCode, Long playerId) {
        campaignService.addPlayerToCampaign(campaignCode, playerId);
        Map<String, Object> message = Map.of(
                "type", "PLAYER_ADDED",
                "playerId", playerId
        );
        broadcaster.broadcastPlayerList(campaignCode, this.campaignService);
    }

    private void handleRemovePlayerFromCampaign(String campaignCode, Long playerId) {
        campaignService.removePlayerFromCampaign(campaignCode, playerId);

        broadcaster.findSessionByPlayerId(campaignCode, playerId).ifPresent(playerSession -> {
            broadcaster.sendJson(playerSession, Map.of(
                    "type", "KICKED_FROM_CAMPAIGN",
                    "message", "You have been removed from the campaign by the DM."
            ));
            connections.remove(playerSession);
            broadcaster.broadcastPlayerList(campaignCode, this.campaignService);
        });
    }

    private void handleDeletePlayer(WebSocketSession session, Long playerId) {
        campaignService.deletePlayer(playerId);
        Map<String, Object> message = Map.of(
                "type", "PLAYER_DELETED",
                "playerId", playerId
        );
        broadcaster.sendJson(session, message);
    }

    private void handleDropItem(String campaignCode, Long playerId, Long itemId, String note) {
        campaignService.dropItem(campaignCode, playerId, itemId, note);
        broadcaster.notifyInventoryChange(campaignCode, playerId, this.playerService);
        broadcaster.notifyFreeItemsChange(campaignCode, this.campaignService);
    }

    private void handlePickUpItem(String campaignCode, Long playerId, Long inventoryId, Long itemId) {
        campaignService.pickUpItem(campaignCode, inventoryId, itemId);
        broadcaster.notifyInventoryChange(campaignCode, playerId, this.playerService);
        broadcaster.notifyFreeItemsChange(campaignCode, this.campaignService);
    }

    // Player Handlers
    private void handleCreatePlayer(String campaignCode, String playerName, Double inventoryCapacity) {
        Player player = playerService.createPlayer(playerName, "Main Inventory", inventoryCapacity, campaignCode);
        Map<String, Object> message = Map.of(
                "type", "PLAYER_CREATED",
                "playerId", player.getId()
        );
        broadcaster.broadcastPlayerList(campaignCode, this.campaignService);
    }

    private void handleTransferItem(String campaignCode, Long giverId, Long getterId, Long itemId) {
        inventoryService.transferItem(giverId, getterId, itemId);

        Player giverPlayer = campaignService.getInventoryOwner(giverId);
        Player getterPlayer = campaignService.getInventoryOwner(getterId);

        broadcaster.notifyInventoryChange(campaignCode, giverPlayer.getId(), this.playerService);
        broadcaster.notifyInventoryChange(campaignCode, getterPlayer.getId(), this.playerService);
    }

    // Item Handlers
    private void handleCreateItem(String campaignCode, String name, String description,
                                  Double size, Double bagCapacity, Long inventoryId) {
        campaignService.createItem(campaignCode, name, description, size, bagCapacity, inventoryId);


        if (inventoryId != null) {
            Player owner = campaignService.getInventoryOwner(inventoryId);
            broadcaster.notifyInventoryChange(campaignCode, owner.getId(), this.playerService);
        } else {
            broadcaster.notifyFreeItemsChange(campaignCode, this.campaignService);
        }
    }

    private void handleDeleteItem(String campaignCode, Long itemId) {
        itemService.deleteItem(itemId);
        Map<String, Object> message = Map.of(
                "type", "ITEM_DELETED",
                "itemId", itemId
        );
        broadcaster.broadcastPlayerList(campaignCode, this.campaignService);
    }

    private void handleChangeItemEquipStatus(String campaignCode, Long itemId, ItemEquipStatus status) {
        itemService.changeItemEquipStatus(itemId, status);
        Long itemOwnerId = campaignService.getItemOwner(itemId).getId();
        broadcaster.notifyInventoryChange(campaignCode, itemOwnerId, this.playerService);
    }

    private void handleChangeItemSize(String campaignCode, Long itemId, Double size) {
        itemService.changeItemSize(itemId, size);
        Long itemOwnerId = campaignService.getItemOwner(itemId).getId();
        broadcaster.notifyInventoryChange(campaignCode, itemOwnerId, this.playerService);
    }

    private void handleChangeItemName(String campaignCode, Long itemId, String name) {
        itemService.changeItemName(itemId, name);
        Long itemOwnerId = campaignService.getItemOwner(itemId).getId();
        broadcaster.notifyInventoryChange(campaignCode, itemOwnerId, this.playerService);
    }

    private void handleChangeItemDescription(String campaignCode, Long itemId, String description) {
        itemService.changeItemDescription(itemId, description);
        Long itemOwnerId = campaignService.getItemOwner(itemId).getId();
        broadcaster.notifyInventoryChange(campaignCode, itemOwnerId, this.playerService);
    }

    // Inventory Handlers
    private void handleDiscardItem(String campaignCode, Long itemId, Long ownerId) {
        itemService.deleteItem(itemId);

        if(ownerId != -1) {
            broadcaster.notifyInventoryChange(campaignCode, ownerId, this.playerService);
        } else {
            broadcaster.notifyFreeItemsChange(campaignCode, campaignService);
        }
    }

    private void handleChangeInventoryCapacity(String campaignCode, Long inventoryId, Double capacity) {
        inventoryService.changeInventoryCapacity(inventoryId, capacity);
        Long inventoryOwnerId = campaignService.getInventoryOwner(inventoryId).getId();
        broadcaster.notifyInventoryChange(campaignCode, inventoryOwnerId, this.playerService);
    }
}
