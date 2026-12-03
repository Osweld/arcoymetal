import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../../../core/auth/services/auth.service';
import { EmployeeDetails } from '../../../employee/models/employee.model';
import { EmployeeService } from '../../../employee/services/employee.service';
import {
  AttendanceIncident,
  INCIDENT_STATUS_LABELS,
  INCIDENT_TYPE_LABELS,
  IncidentStatus,
  IncidentType,
} from '../../models/attendance.model';
import { AttendanceIncidentService } from '../../services/attendance-incident.service';

@Component({
  selector: 'app-attendance-list',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="space-y-6">
      <!-- Page Header -->
      <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">
            Asistencia y Novedades Operativas
          </h1>
          <p class="mt-1 text-sm text-slate-600">
            Control por excepción sobre la jornada ordinaria (44 h/semana): horas extra, trabajo en asueto/descanso, ausencias, tardanzas, permisos, incapacidades y vacaciones.
          </p>
        </div>
        <div class="flex flex-wrap items-center gap-2.5">
          <a
            routerLink="/attendance/holidays"
            class="inline-flex items-center justify-center rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-semibold text-slate-700 shadow-2xs transition-colors hover:bg-slate-50"
          >
            Calendario de Asuetos
          </a>
          <a
            routerLink="/attendance/new"
            class="inline-flex items-center justify-center rounded-lg bg-amber-500 px-4 py-2 text-sm font-semibold text-slate-950 shadow-2xs transition-colors hover:bg-amber-400"
          >
            + Registrar Novedad
          </a>
        </div>
      </div>

      @if (errorMessage()) {
        <div
          role="alert"
          class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800"
        >
          {{ errorMessage() }}
        </div>
      }

      @if (successMessage()) {
        <div
          role="status"
          class="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
        >
          {{ successMessage() }}
        </div>
      }

      <!-- Filters Card -->
      <div class="rounded-xl border border-slate-200 bg-white p-4 shadow-2xs">
        <div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-5">
          <div>
            <label for="filter-employee" class="block text-xs font-medium text-slate-600">
              Empleado
            </label>
            <select
              id="filter-employee"
              [ngModel]="filterEmployeeId()"
              (ngModelChange)="filterEmployeeId.set($event)"
              class="mt-1 block w-full rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900"
            >
              <option value="">Todos</option>
              @for (emp of employees(); track emp.employeeId) {
                <option [value]="emp.employeeId">{{ emp.firstName }} {{ emp.lastName }}</option>
              }
            </select>
          </div>

          <div>
            <label for="filter-from" class="block text-xs font-medium text-slate-600">Desde</label>
            <input
              id="filter-from"
              type="date"
              [ngModel]="filterFromDate()"
              (ngModelChange)="filterFromDate.set($event)"
              class="mt-1 block w-full rounded-lg border border-slate-300 px-2.5 py-1.5 text-sm text-slate-900"
            />
          </div>

          <div>
            <label for="filter-to" class="block text-xs font-medium text-slate-600">Hasta</label>
            <input
              id="filter-to"
              type="date"
              [ngModel]="filterToDate()"
              (ngModelChange)="filterToDate.set($event)"
              class="mt-1 block w-full rounded-lg border border-slate-300 px-2.5 py-1.5 text-sm text-slate-900"
            />
          </div>

          <div>
            <label for="filter-type" class="block text-xs font-medium text-slate-600">
              Tipo de novedad
            </label>
            <select
              id="filter-type"
              [ngModel]="filterType()"
              (ngModelChange)="filterType.set($event)"
              class="mt-1 block w-full rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900"
            >
              <option value="">Todos los tipos</option>
              @for (entry of incidentTypes; track entry.value) {
                <option [value]="entry.value">{{ entry.label }}</option>
              }
            </select>
          </div>

          <div>
            <label for="filter-status" class="block text-xs font-medium text-slate-600">
              Estado
            </label>
            <select
              id="filter-status"
              [ngModel]="filterStatus()"
              (ngModelChange)="filterStatus.set($event)"
              class="mt-1 block w-full rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900"
            >
              <option value="">Todos los estados</option>
              @for (entry of incidentStatuses; track entry.value) {
                <option [value]="entry.value">{{ entry.label }}</option>
              }
            </select>
          </div>
        </div>

        <div class="mt-3 flex items-center justify-end gap-2">
          <button
            type="button"
            (click)="clearFilters()"
            class="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
          >
            Limpiar filtros
          </button>
          <button
            type="button"
            (click)="applyFilters()"
            class="rounded-lg bg-slate-900 px-4 py-1.5 text-xs font-semibold text-white hover:bg-slate-800"
          >
            Filtrar
          </button>
        </div>
      </div>

      <!-- Reject Inline Modal -->
      @if (rejectingIncidentId()) {
        <div
          role="dialog"
          aria-labelledby="reject-dialog-title"
          class="rounded-xl border border-amber-300 bg-amber-50 p-4 shadow-2xs space-y-3"
        >
          <h2 id="reject-dialog-title" class="text-sm font-semibold text-slate-900">
            Rechazar novedad — Motivo obligatorio
          </h2>
          <textarea
            [ngModel]="rejectionReason()"
            (ngModelChange)="rejectionReason.set($event)"
            rows="2"
            maxlength="500"
            placeholder="Indique el motivo por el cual se rechaza esta novedad"
            class="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          ></textarea>
          <div class="flex items-center justify-end gap-2">
            <button
              type="button"
              (click)="closeRejectDialog()"
              class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
            >
              Cancelar
            </button>
            <button
              type="button"
              [disabled]="!rejectionReason().trim()"
              (click)="confirmReject()"
              class="rounded-lg bg-rose-600 px-4 py-1.5 text-xs font-semibold text-white hover:bg-rose-700 disabled:opacity-50"
            >
              Confirmar Rechazo
            </button>
          </div>
        </div>
      }

      <!-- Table Card -->
      <div class="rounded-xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        @if (loading()) {
          <div class="p-8 text-center text-sm text-slate-500">
            Cargando novedades de asistencia...
          </div>
        } @else if (incidents().length === 0) {
          <div class="p-8 text-center text-sm text-slate-500">
            No se encontraron novedades con los filtros seleccionados.
          </div>
        } @else {
          <div tabindex="0" role="region" aria-labelledby="attendance-table-caption" class="table-wrapper">
            <table
              style="--label-2: 'Fecha'; --label-3: 'Novedad'; --label-4: 'Detalle / Desglose'; --label-5: 'Estado'; --label-6: 'Acciones';"
            >
              <caption id="attendance-table-caption" class="visually-hidden">
                Listado paginado de novedades operativas de asistencia
              </caption>
              <thead class="bg-slate-100 text-left text-xs font-bold uppercase tracking-wider text-slate-600">
                <tr>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Empleado</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Fecha</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Novedad</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Detalle / Desglose</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Estado</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Acciones</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-slate-200 text-sm">
                @for (item of incidents(); track item.id) {
                  <tr class="hover:bg-slate-50/80 transition-colors">
                    <th scope="row" class="px-5 py-4 text-left font-normal">
                      <div class="font-semibold text-slate-900">
                        {{ item.employeeFullName || item.employeeId }}
                      </div>
                      @if (item.employeeDui) {
                        <div class="text-xs text-slate-500">DUI {{ item.employeeDui }}</div>
                      }
                    </th>
                    <td class="px-5 py-4 whitespace-nowrap">
                      <div class="font-medium text-slate-800">{{ item.incidentDate }}</div>
                      <div class="mt-0.5 flex flex-wrap gap-1">
                        @if (item.holiday) {
                          <span class="rounded bg-amber-100 px-1.5 py-0.5 text-[10px] font-semibold text-amber-800">
                            Asueto
                          </span>
                        }
                        @if (item.weeklyRestDay) {
                          <span class="rounded bg-indigo-100 px-1.5 py-0.5 text-[10px] font-semibold text-indigo-800">
                            Domingo
                          </span>
                        }
                      </div>
                    </td>
                    <td class="px-5 py-4">
                      <div class="font-medium text-slate-800">{{ typeLabel(item.incidentType) }}</div>
                      @if (item.referenceDocument) {
                        <div class="text-xs text-slate-500">Constancia: {{ item.referenceDocument }}</div>
                      }
                    </td>
                    <td class="px-5 py-4 text-xs text-slate-700">
                      {{ formatMeasurement(item) }}
                      @if (item.rejectionReason) {
                        <div class="mt-1 text-rose-700">Motivo rechazo: {{ item.rejectionReason }}</div>
                      }
                    </td>
                    <td class="px-5 py-4 whitespace-nowrap">
                      <span [class]="statusBadgeClass(item.status)">
                        {{ statusLabel(item.status) }}
                      </span>
                    </td>
                    <td class="px-5 py-4 whitespace-nowrap">
                      <div class="flex flex-wrap items-center gap-1.5">
                        @if (isAdmin() && item.status === 'PENDING') {
                          <button
                            type="button"
                            (click)="approve(item)"
                            class="rounded-md bg-emerald-600 px-2.5 py-1 text-xs font-semibold text-white hover:bg-emerald-700"
                          >
                            Aprobar
                          </button>
                          <button
                            type="button"
                            (click)="openRejectDialog(item.id)"
                            class="rounded-md border border-rose-300 bg-rose-50 px-2.5 py-1 text-xs font-semibold text-rose-700 hover:bg-rose-100"
                          >
                            Rechazar
                          </button>
                        }
                        @if (canEditOrCancel(item)) {
                          <a
                            [routerLink]="['/attendance', item.id, 'edit']"
                            class="rounded-md border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50"
                          >
                            Editar
                          </a>
                          <button
                            type="button"
                            (click)="cancel(item)"
                            class="rounded-md border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                          >
                            Anular
                          </button>
                        }
                      </div>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>

          <!-- Pagination Footer -->
          <div class="flex items-center justify-between border-t border-slate-200 px-4 py-3 text-xs text-slate-600">
            <span>
              Página {{ currentPage() + 1 }} de {{ totalPages() || 1 }} ({{ totalElements() }} registros)
            </span>
            <div class="flex items-center gap-2">
              <button
                type="button"
                [disabled]="!hasPrevious()"
                (click)="goToPage(currentPage() - 1)"
                class="rounded-md border border-slate-300 px-3 py-1 font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40"
              >
                Anterior
              </button>
              <button
                type="button"
                [disabled]="!hasNext()"
                (click)="goToPage(currentPage() + 1)"
                class="rounded-md border border-slate-300 px-3 py-1 font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40"
              >
                Siguiente
              </button>
            </div>
          </div>
        }
      </div>
    </div>
  `,
})
export class AttendanceListComponent implements OnInit {
  private readonly incidentService = inject(AttendanceIncidentService);
  private readonly employeeService = inject(EmployeeService);
  private readonly authService = inject(AuthService);

  readonly isAdmin = this.authService.isAdmin;
  readonly currentUser = this.authService.currentUser;

  readonly employees = signal<EmployeeDetails[]>([]);
  readonly incidents = signal<AttendanceIncident[]>([]);
  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);

  readonly currentPage = signal(0);
  readonly totalPages = signal(0);
  readonly totalElements = signal(0);
  readonly hasNext = signal(false);
  readonly hasPrevious = signal(false);

  readonly filterEmployeeId = signal('');
  readonly filterFromDate = signal('');
  readonly filterToDate = signal('');
  readonly filterType = signal<IncidentType | ''>('');
  readonly filterStatus = signal<IncidentStatus | ''>('');

  readonly rejectingIncidentId = signal<string | null>(null);
  readonly rejectionReason = signal('');

  readonly incidentTypes = (Object.keys(INCIDENT_TYPE_LABELS) as IncidentType[]).map((value) => ({
    value,
    label: INCIDENT_TYPE_LABELS[value],
  }));

  readonly incidentStatuses = (Object.keys(INCIDENT_STATUS_LABELS) as IncidentStatus[]).map(
    (value) => ({
      value,
      label: INCIDENT_STATUS_LABELS[value],
    })
  );

  ngOnInit(): void {
    this.employeeService.getEmployeesPage(0, 100).subscribe({
      next: (page) => this.employees.set(page.content ?? []),
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(
          err.error?.message || 'No se pudo cargar el listado de empleados para los filtros.'
        );
      },
    });
    this.loadIncidents();
  }

  loadIncidents(): void {
    this.loading.set(true);
    this.errorMessage.set(null);
    this.incidentService
      .search(this.currentPage(), 20, {
        employeeId: this.filterEmployeeId() || undefined,
        fromDate: this.filterFromDate() || undefined,
        toDate: this.filterToDate() || undefined,
        type: this.filterType() || undefined,
        status: this.filterStatus() || undefined,
      })
      .subscribe({
        next: (page) => {
          this.incidents.set(page.content);
          this.totalPages.set(page.totalPages);
          this.totalElements.set(page.totalElements);
          this.hasNext.set(page.hasNext);
          this.hasPrevious.set(page.hasPrevious);
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.errorMessage.set(err.error?.message || 'No se pudieron cargar las novedades.');
          this.loading.set(false);
        },
      });
  }

  applyFilters(): void {
    this.currentPage.set(0);
    this.loadIncidents();
  }

  clearFilters(): void {
    this.filterEmployeeId.set('');
    this.filterFromDate.set('');
    this.filterToDate.set('');
    this.filterType.set('');
    this.filterStatus.set('');
    this.currentPage.set(0);
    this.loadIncidents();
  }

  goToPage(page: number): void {
    this.currentPage.set(page);
    this.loadIncidents();
  }

  canEditOrCancel(item: AttendanceIncident): boolean {
    if (item.status === 'REJECTED' || item.status === 'CANCELLED') {
      return false;
    }
    if (this.isAdmin()) {
      return true;
    }
    return item.status === 'PENDING' && item.recordedByUserId === this.currentUser()?.id;
  }

  approve(item: AttendanceIncident): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.incidentService.approve(item.id).subscribe({
      next: () => {
        this.successMessage.set('Novedad aprobada correctamente.');
        this.loadIncidents();
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(err.error?.message || 'No se pudo aprobar la novedad.');
      },
    });
  }

  openRejectDialog(id: string): void {
    this.rejectingIncidentId.set(id);
    this.rejectionReason.set('');
  }

  closeRejectDialog(): void {
    this.rejectingIncidentId.set(null);
    this.rejectionReason.set('');
  }

  confirmReject(): void {
    const id = this.rejectingIncidentId();
    const reason = this.rejectionReason().trim();
    if (!id || !reason) {
      return;
    }
    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.incidentService.reject(id, reason).subscribe({
      next: () => {
        this.closeRejectDialog();
        this.successMessage.set('Novedad rechazada.');
        this.loadIncidents();
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(err.error?.message || 'No se pudo rechazar la novedad.');
      },
    });
  }

  cancel(item: AttendanceIncident): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.incidentService.cancel(item.id, 'Anulada desde gestión de asistencia').subscribe({
      next: () => {
        this.successMessage.set('Novedad anulada.');
        this.loadIncidents();
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(err.error?.message || 'No se pudo anular la novedad.');
      },
    });
  }

  typeLabel(type: IncidentType): string {
    return INCIDENT_TYPE_LABELS[type] ?? type;
  }

  statusLabel(status: IncidentStatus): string {
    return INCIDENT_STATUS_LABELS[status] ?? status;
  }

  statusBadgeClass(status: IncidentStatus): string {
    switch (status) {
      case 'APPROVED':
        return 'inline-flex rounded-full bg-emerald-100 px-2.5 py-0.5 text-xs font-semibold text-emerald-800';
      case 'PENDING':
        return 'inline-flex rounded-full bg-amber-100 px-2.5 py-0.5 text-xs font-semibold text-amber-800';
      case 'REJECTED':
        return 'inline-flex rounded-full bg-rose-100 px-2.5 py-0.5 text-xs font-semibold text-rose-800';
      case 'CANCELLED':
        return 'inline-flex rounded-full bg-slate-200 px-2.5 py-0.5 text-xs font-semibold text-slate-700';
    }
  }

  formatMeasurement(item: AttendanceIncident): string {
    if (item.incidentType === 'OVERTIME' || item.incidentType === 'HOLIDAY_OR_REST_DAY_WORK') {
      const range =
        item.startTime && item.endTime
          ? `${item.startTime.slice(0, 5)}–${item.endTime.slice(0, 5)} • `
          : '';
      const parts: string[] = [];
      if (item.ordinaryDaytimeHours > 0) parts.push(`${item.ordinaryDaytimeHours.toFixed(2)}h ord. diurnas`);
      if (item.ordinaryNighttimeHours > 0) parts.push(`${item.ordinaryNighttimeHours.toFixed(2)}h ord. nocturnas`);
      if (item.daytimeOvertimeHours > 0) parts.push(`${item.daytimeOvertimeHours.toFixed(2)}h extra diurnas`);
      if (item.nighttimeOvertimeHours > 0) parts.push(`${item.nighttimeOvertimeHours.toFixed(2)}h extra nocturnas`);
      return `${range}${parts.join(' / ')}`;
    }
    if (item.unit === 'MINUTES') {
      return `${Math.round(item.quantity)} minutos`;
    }
    if (item.unit === 'HOURS') {
      return `${item.quantity.toFixed(2)} horas`;
    }
    return item.quantity === 0.5 ? 'Medio día (0.5)' : `${item.quantity.toFixed(1)} día`;
  }
}
