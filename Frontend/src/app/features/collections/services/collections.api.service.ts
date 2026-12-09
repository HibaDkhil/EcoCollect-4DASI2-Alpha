import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiBaseService } from '../../../core/services/api-base.service';
import { CollectionRequestItem, CollectionTaskItem } from '../models/collection.model';

@Injectable({ providedIn: 'root' })
export class CollectionApiService extends ApiBaseService {
  private endpoint = `${this.baseUrl}/collections`;

  getRequests(): Observable<CollectionRequestItem[]> {
    return this.http.get<CollectionRequestItem[]>(`${this.endpoint}/requests`);
  }

  createRequest(payload: { citizenId: string; description: string; latitude?: number; longitude?: number }): Observable<CollectionRequestItem> {
    return this.http.post<CollectionRequestItem>(`${this.endpoint}/requests`, payload);
  }

  getNearbyCenters(requestId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.endpoint}/requests/${requestId}/recycling-centers`);
  }

  createTask(requestId: number, agentId: string): Observable<CollectionTaskItem> {
    return this.http.post<CollectionTaskItem>(`${this.endpoint}/requests/${requestId}/tasks`, { agentId });
  }

  getTasks(): Observable<CollectionTaskItem[]> {
    return this.http.get<CollectionTaskItem[]>(`${this.endpoint}/tasks`);
  }

  startTask(taskId: number): Observable<CollectionTaskItem> {
    return this.http.patch<CollectionTaskItem>(`${this.endpoint}/tasks/${taskId}/start`, {});
  }

  completeTask(taskId: number, collectedWeight: number): Observable<CollectionTaskItem> {
    return this.http.patch<CollectionTaskItem>(`${this.endpoint}/tasks/${taskId}/complete`, { collectedWeight });
  }
}
