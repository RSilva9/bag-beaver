import { goto } from "$app/navigation";
import { get } from "svelte/store";
import { locale, t } from "./i18n";
import { type GameData, type CampaignSummary, type DMData, type Player, type PlayerSummary } from "./types";

export const game = $state<GameData>({
    connected: false,
    campaigns: [] as CampaignSummary[],
    player: null as Player | null,
    party: null as PlayerSummary[] | null,
    dmData: null as DMData | null,
    campaignCode: null as string | null,
    error: null as string | null
});

let ws: WebSocket | null = null;
let retry = 0;
let token: string | null = null;

function loadToken() {
    token = localStorage.getItem("sessionToken");
}

export function connect() {
    if(ws) return;

    const protocol = location.protocol === 'https:' ? 'wss' : 'ws';
    ws = new WebSocket(`${protocol}://${location.host}/ws`);
    
    ws.onopen = () => {
        game.connected = true;
        retry = 0;

        loadToken();

        if(token) {
            send('RESUME_SESSION', { token });
        }
        send('GET_CAMPAIGNS');

    }

    ws.onmessage = (event) => {
        handle(JSON.parse(event.data));
    }
    
    ws.onclose = () => {
        game.connected = false;
        ws = null;
        setTimeout(connect, Math.min(1000 * 2 ** retry++, 10000));
    }
}

export function send(type: any, fields = {}) {
    if(ws?.readyState !== WebSocket.OPEN) {
        game.error = t(get(locale), 'notConnectedToServer');
        return;
    }
    
    ws.send(JSON.stringify({ type, ...fields }));
}

export function handle(msg: any) {
    switch(msg.type) {
        case 'CAMPAIGN_LIST':
            game.campaigns = msg.campaigns;
            game.error = null;            
            break;

        case 'CAMPAIGN_JOINED':
            game.player = msg.player;
            game.campaignCode = msg.campaignCode;
            game.error = null;

            localStorage.setItem("sessionToken", msg.token);
            goto(`/campaign/${msg.campaignCode}`);
            break;

        case 'CAMPAIGN_JOINED_AS_DM':
            game.error = null;
            game.dmData = msg.campaign;
            game.campaignCode = msg.campaign.campaignSummary.code;
            goto(`/campaign/${game.campaignCode}/dm`);

            localStorage.setItem("sessionToken", msg.token);
            break;

        case 'KICKED_FROM_CAMPAIGN':
            game.player = null;
            break;

        case 'PLAYER_LIST':
            game.party = msg.players
            break;

        case 'DM_PLAYER_LIST':
            if(game.dmData){
                game.dmData.players = msg.players;
            }
            break;

        case 'FREE_ITEMS_UPDATED':
            console.log(msg)
            if(game.dmData) {
                game.dmData.freeItems = msg.freeItems;
            }
            break;

        case 'INVENTORY_UPDATED':
            if(game.player) {
                game.player.inventory = msg.inventory;
            }
            break;

        case 'PLAYER_INVENTORY_UPDATED':
            if(game.dmData) {
                const index = game.dmData.players.findIndex(p => p.id === msg.player.id);
                if(index !== -1) {
                    game.dmData.players[index] = msg.player;
                }
            }
            break;

        case 'PLAYER_UPDATED':
            if(game.party) {
                const index = game.party.findIndex(p => p.id === msg.player.id);
                if(index !== -1) {
                    game.party[index] = msg.player;
                }
            }
            break;

        case 'SESSION_RESUMED':
            if(msg.role === "PLAYER") {
                game.player = msg.player;
                send('JOIN_CAMPAIGN', { playerName: msg.player.name, campaignCode: msg.campaignCode });
            } else {
                game.dmData = msg.campaign;
                send('JOIN_CAMPAIGN_AS_DM', { dmSecret: msg.campaign.dmSecret, campaignCode: msg.campaign.campaignSummary.code });
            }
            game.error = null;
            break;

        case 'INVALID_SESSION':
            localStorage.clear();
            break;

        case 'ERROR':
            game.error = msg.message;
            break;

        default:
            console.log('Unhandled message.', msg)
    }
}