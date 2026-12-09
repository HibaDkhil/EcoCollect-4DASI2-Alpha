import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiBaseService } from '../../../core/services/api-base.service';
import { Campaign } from '../models/campaign.model';

@Injectable({ providedIn: 'root' })
export class CampaignApiService extends ApiBaseService {
  private endpoint = `${this.baseUrl}/campaigns`;

  getAll(): Observable<Campaign[]> {
    return this.http.get<Campaign[]>(this.endpoint);
  }

  create(payload: Partial<Campaign>): Observable<Campaign> {
    return this.http.post<Campaign>(this.endpoint, payload);
  }

  participate(id: number, userId: string): Observable<any> {
    return this.http.post<any>(`${this.endpoint}/${id}/participate`, {}, { params: { userId } });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.endpoint}/${id}`);
  }
}
