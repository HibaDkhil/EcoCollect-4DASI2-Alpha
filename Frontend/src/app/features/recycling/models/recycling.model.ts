export interface RecyclingCenter {
  id: number;
  name: string;
  address: string;
  city: string;
  latitude: number;
  longitude: number;
  acceptedMaterials: string[];
  capacityKg: number;
  active: boolean;
  phone?: string;
  distanceKm?: number;
}

export interface RecyclingRecord {
  id: number;
  centerId: number;
  centerName: string;
  citizenId: string;
  materialType: string;
  weightKg: number;
  pointsEarned: number;
  recycledAt: string;
}
