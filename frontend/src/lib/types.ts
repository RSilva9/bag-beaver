export type Player = {
    id: number;
    name: string;
    inventory: Inventory;
    playerRole: 'DM' | 'PLAYER';
}

export type Inventory = {
    id: number;
    name: string;
    capacity: number;
    used: number;
    items: Item[];
}

export type Item = {
    id: number;
    name: string;
    description: string;
    size: number;
    realSize: number;
    bag: Inventory | null;
}

export type FreeItem = {
    item: Item;
    note: string;
}

export type CampaignSummary = {
    code: string;
    name: string;
}

export type BagSummary = {
    id: number;
    name: string;
    availableCapacity: number; 
}

export type PlayerSummary = {
    id: number;
    name: string;
    inventoryId: number;
    availableCapacity: number;
    bags: BagSummary[];
}

export type DMData = {
    campaignSummary: CampaignSummary;
    players: Player[];
    freeItems: FreeItem[];
    dmSecret: string;
}

export type GameData = {
    connected: boolean;
    campaigns: CampaignSummary[];
    player: Player | null;
    party: PlayerSummary[] | null;
    dmData: DMData | null;
    campaignCode: string | null;
    error: string | null;
}