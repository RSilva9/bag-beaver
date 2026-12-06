export type Player = {
    id: number;
    name: string;
    inventory: Inventory;
}

export type Inventory = {
    id: number;
    name: string;
    capacity: number;
    usedSize: number;
    items: Item[];
}

export type Item = {
    id: number;
    name: string;
    description: string;
    size: number;
    bag: Inventory | null;
}

