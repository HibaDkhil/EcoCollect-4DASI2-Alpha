import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiBaseService } from '../../../core/services/api-base.service';
import { RecyclingCenter, RecyclingRecord } from '../models/recycling.model';

@Injectable({ providedIn: 'root' })
export class RecyclingCenterApiService extends ApiBaseService {
  private endpoint = `${this.baseUrl}/recycling`;

  getCenters(): Observable<RecyclingCenter[]> {
    return this.http.get<RecyclingCenter[]>(`${this.endpoint}/centers`);
  }

  createCenter(payload: Partial<RecyclingCenter>): Observable<RecyclingCenter> {
    return this.http.post<RecyclingCenter>(`${this.endpoint}/centers`, payload);
  }

  deleteCenter(id: number): Observable<void> {
    return this.http.delete<void>(`${this.endpoint}/centers/${id}`);
  }

  getRecords(): Observable<RecyclingRecord[]> {
    return this.http.get<RecyclingRecord[]>(`${this.endpoint}/records`);
  }

  createRecord(payload: { centerId: number; citizenId: string; materialType: string; weightKg: number }): Observable<RecyclingRecord> {
    return this.http.post<RecyclingRecord>(`${this.endpoint}/records`, payload);
  }
}
