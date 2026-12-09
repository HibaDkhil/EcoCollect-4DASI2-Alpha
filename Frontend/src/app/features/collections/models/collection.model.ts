export interface CollectionRequestItem {
  id: number;
  citizenId: string;
  reportId?: number;
  description: string;
  latitude?: number;
  longitude?: number;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'COMPLETED' | 'CANCELLED';
  createdAt?: string;
}

export interface CollectionTaskItem {
  id: number;
  requestId: number;
  agentId?: string;
  status: 'UNASSIGNED' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  collectedWeight?: number;
  scheduledDate?: string;
  completedDate?: string;
}
