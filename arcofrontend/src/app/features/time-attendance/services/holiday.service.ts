import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Holiday, HolidayPayload } from '../models/attendance.model';

@Injectable({
  providedIn: 'root',
})
export class HolidayService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/v1/holidays';

  listHolidays(year?: number): Observable<Holiday[]> {
    let params = new HttpParams();
    if (year !== undefined) {
      params = params.set('year', year.toString());
    }
    return this.http.get<Holiday[]>(this.apiUrl, { params });
  }

  createHoliday(payload: HolidayPayload): Observable<Holiday> {
    return this.http.post<Holiday>(this.apiUrl, payload);
  }

  updateHoliday(id: string, payload: HolidayPayload): Observable<Holiday> {
    return this.http.put<Holiday>(`${this.apiUrl}/${id}`, payload);
  }

  deleteHoliday(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
