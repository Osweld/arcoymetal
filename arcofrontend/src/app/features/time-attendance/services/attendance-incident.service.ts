import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AttendanceIncident,
  AttendanceIncidentPage,
  AttendanceSearchFilters,
  RecordAttendanceIncidentPayload,
  RecordAttendanceIncidentRangePayload,
  UpdateAttendanceIncidentPayload,
} from '../models/attendance.model';

@Injectable({
  providedIn: 'root',
})
export class AttendanceIncidentService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/v1/attendance-incidents';

  search(
    page = 0,
    size = 20,
    filters?: AttendanceSearchFilters
  ): Observable<AttendanceIncidentPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filters?.employeeId) {
      params = params.set('employeeId', filters.employeeId);
    }
    if (filters?.fromDate) {
      params = params.set('fromDate', filters.fromDate);
    }
    if (filters?.toDate) {
      params = params.set('toDate', filters.toDate);
    }
    if (filters?.type) {
      params = params.set('type', filters.type);
    }
    if (filters?.status) {
      params = params.set('status', filters.status);
    }

    return this.http.get<AttendanceIncidentPage>(this.apiUrl, { params });
  }

  getById(id: string): Observable<AttendanceIncident> {
    return this.http.get<AttendanceIncident>(`${this.apiUrl}/${id}`);
  }

  record(payload: RecordAttendanceIncidentPayload): Observable<AttendanceIncident> {
    return this.http.post<AttendanceIncident>(this.apiUrl, payload);
  }

  recordRange(payload: RecordAttendanceIncidentRangePayload): Observable<AttendanceIncident[]> {
    return this.http.post<AttendanceIncident[]>(`${this.apiUrl}/range`, payload);
  }

  update(id: string, payload: UpdateAttendanceIncidentPayload): Observable<AttendanceIncident> {
    return this.http.put<AttendanceIncident>(`${this.apiUrl}/${id}`, payload);
  }

  approve(id: string): Observable<AttendanceIncident> {
    return this.http.post<AttendanceIncident>(`${this.apiUrl}/${id}/approve`, {});
  }

  reject(id: string, rejectionReason: string): Observable<AttendanceIncident> {
    return this.http.post<AttendanceIncident>(`${this.apiUrl}/${id}/reject`, {
      rejectionReason,
    });
  }

  cancel(id: string, cancellationReason?: string): Observable<AttendanceIncident> {
    return this.http.post<AttendanceIncident>(`${this.apiUrl}/${id}/cancel`, {
      cancellationReason: cancellationReason || null,
    });
  }
}
