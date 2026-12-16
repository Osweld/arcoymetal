import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  CreatePayrollRunRequest,
  CreateSalaryAdvanceRequest,
  PagedPayrollRunsResponse,
  PagedSalaryAdvancesResponse,
  PayrollItemDetail,
  PayrollListFilters,
  PayrollRunDetail,
  SalaryAdvance,
  SalaryAdvanceFilters,
} from '../models/payroll.model';

@Injectable({ providedIn: 'root' })
export class PayrollService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/v1/payrolls';

  list(page = 0, size = 20, filters: PayrollListFilters = {}): Observable<PagedPayrollRunsResponse> {
    let params = new HttpParams().set('page', page).set('size', size);

    if (filters.status) {
      params = params.set('status', filters.status);
    }
    if (filters.frequency) {
      params = params.set('frequency', filters.frequency);
    }
    if (filters.year) {
      params = params.set('year', String(filters.year));
    }

    return this.http.get<PagedPayrollRunsResponse>(this.baseUrl, { params });
  }

  create(request: CreatePayrollRunRequest): Observable<PayrollRunDetail> {
    return this.http.post<PayrollRunDetail>(this.baseUrl, request);
  }

  getDetail(id: string): Observable<PayrollRunDetail> {
    return this.http.get<PayrollRunDetail>(`${this.baseUrl}/${id}`);
  }

  getItemDetail(payrollRunId: string, itemId: string): Observable<PayrollItemDetail> {
    return this.http.get<PayrollItemDetail>(`${this.baseUrl}/${payrollRunId}/items/${itemId}`);
  }

  recalculate(id: string): Observable<PayrollRunDetail> {
    return this.http.post<PayrollRunDetail>(`${this.baseUrl}/${id}/recalculate`, {});
  }

  finalizeRun(id: string): Observable<PayrollRunDetail> {
    return this.http.post<PayrollRunDetail>(`${this.baseUrl}/${id}/finalize`, {});
  }

  listAdvances(
    page = 0,
    size = 20,
    filters: SalaryAdvanceFilters = {}
  ): Observable<PagedSalaryAdvancesResponse> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filters.employeeId) {
      params = params.set('employeeId', filters.employeeId);
    }
    if (filters.status) {
      params = params.set('status', filters.status);
    }
    return this.http.get<PagedSalaryAdvancesResponse>(`${this.baseUrl}/advances`, { params });
  }

  createAdvance(request: CreateSalaryAdvanceRequest): Observable<SalaryAdvance> {
    return this.http.post<SalaryAdvance>(`${this.baseUrl}/advances`, request);
  }

  cancelAdvance(advanceId: string, reason?: string): Observable<SalaryAdvance> {
    return this.http.post<SalaryAdvance>(`${this.baseUrl}/advances/${advanceId}/cancel`, {
      reason: reason?.trim() || null,
    });
  }
}
