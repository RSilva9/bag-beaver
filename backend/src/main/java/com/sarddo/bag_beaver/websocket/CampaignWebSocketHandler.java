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
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
                case "GRANT_ITEM_TO_PLAYER" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    String itemName = root.get("itemName").asString();
                    String itemDescription = root.get("itemDescription").asString();
                    Double itemSize = root.get("itemSize").asDouble();
                    Long playerId = root.get("playerId").asLong();
                    Double bagCapacity = root.has("bagCapacity") ? root.get("bagCapacity").asDouble() : null;

                    handleGrantItemToPlayer(campaignCode, playerId, itemName, itemDescription, itemSize, bagCapacity);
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
                    Long itemId = root.get("itemId").asLong();

                    handlePickUpItem(campaignCode, playerId, itemId);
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
                case "MOVE_IN_OR_OUT_OF_BAG" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long playerId = root.get("playerId").asLong();
                    Long itemId = root.get("itemId").asLong();
                    Long bagId = root.get("bagId").asLong();
                    Boolean into = root.get("into").asBoolean();

                    handleMoveInOrOutOfBag(campaignCode, itemId, bagId, into, playerId);
                }
                case "CREATE_ITEM" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    String itemName = root.get("itemName").asString();
                    String itemDescription = root.get("itemDescription").asString();
                    Double itemSize = root.get("itemSize").asDouble();

                    handleCreateItem(campaignCode, itemName, itemDescription, itemSize);
                });
                case "CREATE_BAG" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    String itemName = root.get("itemName").asString();
                    String itemDescription = root.get("itemDescription").asString();
                    Double itemSize = root.get("itemSize").asDouble();
                    Double bagCapacity = root.get("bagCapacity").asDouble();

                    handleCreateBag(campaignCode, itemName, itemDescription, itemSize, bagCapacity);
                });
                case "DELETE_ITEM" -> requireDM(session, () -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();

                    handleDeleteItem(campaignCode, itemId);
                });
                case "CHANGE_ITEM_SIZE" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();
                    Double itemSize = root.get("itemSize").asDouble();

                    handleChangeItemSize(campaignCode, itemId, itemSize);
                }
                case "CHANGE_ITEM_NAME" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();
                    String itemName = root.get("itemName").asString();

                    handleChangeItemName(campaignCode, itemId, itemName);
                }
                case "CHANGE_ITEM_DESCRIPTION" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();
                    String itemDescription = root.get("itemDescription").asString();

                    handleChangeItemDescription(campaignCode, itemId, itemDescription);
                }
                case "DISCARD_ITEM" -> {
                    String campaignCode = root.get("campaignCode").asString();
                    Long itemId = root.get("itemId").asLong();

                    handleDiscardItem(campaignCode, itemId);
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

        Map<String, Object> message = Map.of(
                "type", "CAMPAIGN_JOINED",
                "player", player
        );

        Connection connection = new Connection(
                campaignCode,
                player.id(),
                PlayerRole.PLAYER
        );

        String token = generateToken();

        sessions.put(token, connection);
        connections.put(session, new Connection(campaignCode, player.id(), PlayerRole.PLAYER));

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

        sessions.put(token, connection);
        connections.put(session, new Connection(campaignCode, null, PlayerRole.DM));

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
                    "player", player
            ));

            broadcaster.broadcastPlayerList(
                    connection.campaignCode(), campaignService
            );
        } else {
            DMCampaignData data = campaignService.getDMCampaignData(
                    connection.campaignCode()
            );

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

    private void handleGrantItemToPlayer(String campaignCode, Long playerId, String itemName,
                                         String itemDescription, Double itemSize, Double bagCapacity) {
        campaignService.grantItemToPlayer(itemName, itemDescription, itemSize, bagCapacity, playerId);

        broadcaster.notifyInventoryChange(campaignCode, playerId, this.playerService);
    }

    private void handleDropItem(String campaignCode, Long playerId, Long itemId, String note) {
        campaignService.dropItem(campaignCode, playerId, itemId, note);
        broadcaster.notifyInventoryChange(campaignCode, playerId, this.playerService);
        broadcaster.notifyDroppedItemsChange(campaignCode, this.campaignService);
    }

    private void handlePickUpItem(String campaignCode, Long playerId, Long itemId) {
        campaignService.pickUpItem(campaignCode, playerId, itemId);
        broadcaster.notifyInventoryChange(campaignCode, playerId, this.playerService);
        broadcaster.notifyDroppedItemsChange(campaignCode, this.campaignService);
    }

    // Player Handlers
    private void handleCreatePlayer(String campaignCode, String playerName, Double inventoryCapacity) {
        Player player = playerService.createPlayer(playerName, "main", inventoryCapacity, campaignCode);
        Map<String, Object> message = Map.of(
                "type", "PLAYER_CREATED",
                "playerId", player.getId()
        );
        broadcaster.broadcastPlayerList(campaignCode, this.campaignService);
    }

    private void handleTransferItem(String campaignCode, Long giverId, Long getterId, Long itemId) {
        playerService.transferItem(giverId, getterId, itemId);
        broadcaster.notifyInventoryChange(campaignCode, giverId, this.playerService);
        broadcaster.notifyInventoryChange(campaignCode, getterId, this.playerService);
    }

    private void handleMoveInOrOutOfBag(String campaignCode, Long itemId, Long bagId, Boolean into, Long playerId) {
        playerService.moveInOrOutOfBag(itemId, bagId, into, playerId);
        broadcaster.notifyInventoryChange(campaignCode, playerId, this.playerService);
    }

    // Item Handlers
    private void handleCreateItem(String campaignCode, String name, String description, Double size) {
        Item item = itemService.createItem(name, description, size);
        Map<String, Object> message = Map.of(
                "type", "ITEM_CREATED",
                "itemId", item.getId()
        );
        Optional<WebSocketSession> dmSession = broadcaster.findDmSession(campaignCode);
        dmSession.ifPresent(webSocketSession -> broadcaster.sendJson(webSocketSession, message));
    }

    private void handleCreateBag(String campaignCode, String name, String description, Double size, Double bagCapacity) {
        Item bag = itemService.createBag(name, description, size, bagCapacity);

        Map<String, Object> message = Map.of(
                "type", "ITEM_CREATED",
                "itemId", bag.getId()
        );

        Optional<WebSocketSession> dmSession = broadcaster.findDmSession(campaignCode);
        dmSession.ifPresent(webSocketSession -> broadcaster.sendJson(webSocketSession, message));
    }

    private void handleDeleteItem(String campaignCode, Long itemId) {
        itemService.deleteItem(itemId);
        Map<String, Object> message = Map.of(
                "type", "ITEM_DELETED",
                "itemId", itemId
        );
        broadcaster.broadcastPlayerList(campaignCode, this.campaignService);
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
    private void handleDiscardItem(String campaignCode, Long itemId) {
        Player itemOwner = campaignService.getItemOwner(itemId);
        inventoryService.discardItem(itemId, itemOwner.getInventory().getId());
        broadcaster.notifyInventoryChange(campaignCode, itemOwner.getId(), this.playerService);
    }

    private void handleChangeInventoryCapacity(String campaignCode, Long inventoryId, Double capacity) {
        inventoryService.changeInventoryCapacity(inventoryId, capacity);
        Long inventoryOwnerId = campaignService.getInventoryOwner(inventoryId).getId();
        broadcaster.notifyInventoryChange(campaignCode, inventoryOwnerId, this.playerService);
    }
}
