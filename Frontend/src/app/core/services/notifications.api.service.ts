import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiBaseService } from './api-base.service';

export interface NotificationItem {
  id: number;
  userId: string;
  title: string;
  message: string;
  category: string;
  sourceService: string;
  status: string;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationsApiService extends ApiBaseService {
  private endpoint = `${this.baseUrl}/notifications`;

  getForUser(userId: string): Observable<NotificationItem[]> {
    return this.http.get<NotificationItem[]>(`${this.endpoint}/${encodeURIComponent(userId)}`);
  }

  markRead(id: number): Observable<NotificationItem> {
    return this.http.patch<NotificationItem>(`${this.endpoint}/${id}/read`, {});
  }
}
