export interface Campaign {
  id: number;
  title: string;
  description: string;
  location?: string;
  startDate: string;
  endDate: string;
  status: 'UPCOMING' | 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
  targetParticipants?: number;
  organizerId?: string;
}
