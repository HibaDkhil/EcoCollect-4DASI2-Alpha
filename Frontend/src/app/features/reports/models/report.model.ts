export interface Report {
  id: number;
  title: string;
  description: string;
  category: 'ILLEGAL_DUMPING' | 'OVERFLOWING_BIN' | 'POLLUTION' | 'HAZARDOUS_WASTE' | 'OTHER';
  status: 'PENDING' | 'IN_REVIEW' | 'VALIDATED' | 'RESOLVED' | 'REJECTED';
  location?: string;
  reporterId?: string;
  createdAt?: string;
}

export interface ReportRequest {
  title: string;
  description: string;
  category: string;
  location?: string;
  reporterId?: string;
}
