import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiBaseService } from '../../../core/services/api-base.service';
import { Report, ReportRequest } from '../models/report.model';

@Injectable({ providedIn: 'root' })
export class ReportApiService extends ApiBaseService {
  private endpoint = `${this.baseUrl}/reports`;

  getAll(): Observable<Report[]> {
    return this.http.get<Report[]>(this.endpoint);
  }

  create(payload: ReportRequest): Observable<Report> {
    return this.http.post<Report>(this.endpoint, payload);
  }

  updateStatus(id: number, status: string): Observable<Report> {
    return this.http.patch<Report>(`${this.endpoint}/${id}/status`, {}, { params: { status } });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.endpoint}/${id}`);
  }
}
