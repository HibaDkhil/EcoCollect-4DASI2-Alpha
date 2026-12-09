export interface RewardProfile {
  id: number;
  userId: string;
  displayName: string;
  totalPoints: number;
  badgeLevel: string;
  updatedAt: string;
}

export interface RewardTransaction {
  id: number;
  userId: string;
  points: number;
  reason: string;
  sourceService: string;
  createdAt: string;
}

export interface RewardCatalogItem {
  id: number;
  title: string;
  description: string;
  pointsCost: number;
  active: boolean;
}
