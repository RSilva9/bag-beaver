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
    bag: Inventory | null;
}

export type DroppedItem = {
    item: Item;
    note: string;
}

export type CampaignSummary = {
    code: string;
    name: string;
}

export type PlayerSummary = {
    id: number;
    name: string;
    used: number;
    max: number;
}

export type DMData = {
    campaignSummary: CampaignSummary;
    players: Player[];
    droppedItems: DroppedItem[];
}


