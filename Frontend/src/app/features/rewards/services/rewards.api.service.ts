import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiBaseService } from '../../../core/services/api-base.service';
import { RewardCatalogItem, RewardProfile, RewardTransaction } from '../models/reward.model';

@Injectable({ providedIn: 'root' })
export class RewardSummaryApiService extends ApiBaseService {
  private endpoint = `${this.baseUrl}/rewards`;

  getLeaderboard(): Observable<RewardProfile[]> {
    return this.http.get<RewardProfile[]>(`${this.endpoint}/leaderboard`);
  }

  getProfile(userId: string): Observable<RewardProfile> {
    return this.http.get<RewardProfile>(`${this.endpoint}/profiles/${encodeURIComponent(userId)}`);
  }

  getTransactions(userId?: string): Observable<RewardTransaction[]> {
    return this.http.get<RewardTransaction[]>(`${this.endpoint}/transactions`, userId ? { params: { userId } } : {});
  }

  getCatalog(): Observable<RewardCatalogItem[]> {
    return this.http.get<RewardCatalogItem[]>(`${this.endpoint}/catalog`);
  }

  redeem(userId: string, catalogItemId: number): Observable<RewardProfile> {
    return this.http.post<RewardProfile>(`${this.endpoint}/redeem`, { userId, catalogItemId });
  }
}
