export interface PageResponse<T> {
  content: T[];
  totalElements: number;
}

export interface ImpactEvent {
  id: string;
  eventId: string;
  eventType: string;
  sourceService: string;
  occurredAt: string;
  processed: boolean;
}

export interface CarbonSaving {
  id: string;
  material: string;
  recycledWeight: number;
  emissionFactor: number;
  co2Saved: number;
  emissionFactorSource: string;
  calculationDate: string;
}
