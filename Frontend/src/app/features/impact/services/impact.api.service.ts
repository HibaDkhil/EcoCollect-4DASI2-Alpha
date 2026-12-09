import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiBaseService } from '../../../core/services/api-base.service';
import { CarbonSaving, ImpactEvent, PageResponse } from '../models/impact.model';

@Injectable({ providedIn: 'root' })
export class ImpactSummaryApiService extends ApiBaseService {
  private endpoint = `${this.baseUrl}/impact`;

  getEvents(): Observable<PageResponse<ImpactEvent>> {
    return this.http.get<PageResponse<ImpactEvent>>(`${this.endpoint}/events`);
  }

  getCarbonSavings(): Observable<PageResponse<CarbonSaving>> {
    return this.http.get<PageResponse<CarbonSaving>>(`${this.endpoint}/carbon-savings`);
  }

  calculateCarbonSaving(payload: {
    material: string;
    recycledWeight: number;
    emissionFactor: number;
    emissionFactorSource: string;
  }): Observable<CarbonSaving> {
    return this.http.post<CarbonSaving>(`${this.endpoint}/carbon-savings/calculate`, payload);
  }
}
