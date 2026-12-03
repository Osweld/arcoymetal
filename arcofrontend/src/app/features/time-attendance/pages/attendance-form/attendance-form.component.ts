import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../../../core/auth/services/auth.service';
import { EmployeeDetails } from '../../../employee/models/employee.model';
import { EmployeeService } from '../../../employee/services/employee.service';
import {
  INCIDENT_TYPE_LABELS,
  IncidentType,
  IncidentUnit,
} from '../../models/attendance.model';
import { AttendanceIncidentService } from '../../services/attendance-incident.service';

const MAX_DATE_RANGE_DAYS = 60;

@Component({
  selector: 'app-attendance-form',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="mx-auto max-w-3xl space-y-6">
      <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">
            {{ isEditMode() ? 'Editar Novedad de Asistencia' : 'Registrar Novedad de Asistencia' }}
          </h1>
          <p class="mt-1 text-sm text-slate-600">
            @if (isAdmin()) {
              Las novedades registradas por Administración quedan aprobadas de inmediato.
            } @else {
              Las novedades registradas por Gerencia quedan pendientes de aprobación administrativa.
            }
          </p>
        </div>
        <a
          routerLink="/attendance"
          class="inline-flex items-center justify-center rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-semibold text-slate-700 hover:bg-slate-50"
        >
          Volver al Listado
        </a>
      </div>

      @if (errorMessage()) {
        <div
          role="alert"
          class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800"
        >
          {{ errorMessage() }}
        </div>
      }

      @if (loading()) {
        <div class="rounded-xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500">
          Cargando datos de la novedad...
        </div>
      } @else {
        <form
          [formGroup]="form"
          (ngSubmit)="onSubmit()"
          novalidate
          class="rounded-xl border border-slate-200 bg-white p-6 shadow-2xs space-y-6"
        >
          <fieldset class="space-y-4">
            <legend class="text-sm font-semibold uppercase tracking-wide text-slate-500">
              Datos generales
            </legend>

            <div class="grid gap-4 sm:grid-cols-2">
              <div>
                <label for="employeeId" class="block text-sm font-medium text-slate-700">
                  Empleado <span class="text-rose-600">*</span>
                </label>
                <select
                  id="employeeId"
                  formControlName="employeeId"
                  aria-describedby="employee-help"
                  class="mt-1 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20 disabled:bg-slate-100"
                >
                  <option value="">
                    {{ loadingEmployees() ? 'Cargando empleados...' : 'Seleccione un empleado' }}
                  </option>
                  @for (emp of employees(); track emp.employeeId) {
                    <option [value]="emp.employeeId">
                      {{ emp.firstName }} {{ emp.lastName }} — DUI {{ emp.dui }}
                    </option>
                  }
                </select>
                <p id="employee-help" class="mt-1 text-xs text-slate-500">
                  @if (loadingEmployees()) {
                    Obteniendo listado de empleados...
                  } @else if (employees().length === 0) {
                    No hay empleados disponibles para seleccionar.
                  } @else {
                    {{ employees().length }} empleado(s) disponible(s).
                  }
                </p>
              </div>

              <div>
                <label for="incidentType" class="block text-sm font-medium text-slate-700">
                  Tipo de novedad <span class="text-rose-600">*</span>
                </label>
                <select
                  id="incidentType"
                  formControlName="incidentType"
                  (change)="onIncidentTypeChange()"
                  class="mt-1 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                >
                  @for (entry of incidentTypes; track entry.value) {
                    <option [value]="entry.value">{{ entry.label }}</option>
                  }
                </select>
              </div>
            </div>

            @if (isDateRangeMode()) {
              <div class="grid gap-4 sm:grid-cols-2">
                <div>
                  <label for="incidentDate" class="block text-sm font-medium text-slate-700">
                    Fecha de inicio <span class="text-rose-600">*</span>
                  </label>
                  <input
                    id="incidentDate"
                    type="date"
                    formControlName="incidentDate"
                    (change)="onStartDateChange()"
                    class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                  />
                </div>
                <div>
                  <label for="endDate" class="block text-sm font-medium text-slate-700">
                    Fecha de fin <span class="text-rose-600">*</span>
                  </label>
                  <input
                    id="endDate"
                    type="date"
                    formControlName="endDate"
                    [min]="startDateValue()"
                    (change)="onEndDateChange()"
                    class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                  />
                </div>
              </div>
              @if (rangeValidationError()) {
                <p role="alert" class="text-xs font-medium text-rose-700">
                  {{ rangeValidationError() }}
                </p>
              } @else if (rangeDaysCount() !== null) {
                <p class="rounded-lg bg-amber-50 border border-amber-200 px-3.5 py-2 text-xs text-amber-900">
                  Se registrarán <strong>{{ rangeDaysCount() }} día(s)</strong> consecutivos (1.0 día por fecha) para mantener trazabilidad exacta en cada corte de planilla.
                </p>
              }
            } @else {
              <div class="max-w-xs">
                <label for="incidentDate" class="block text-sm font-medium text-slate-700">
                  Fecha de la novedad <span class="text-rose-600">*</span>
                </label>
                <input
                  id="incidentDate"
                  type="date"
                  formControlName="incidentDate"
                  class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                />
              </div>
            }
          </fieldset>

          <!-- Dynamic Measurement Section -->
          <fieldset class="space-y-4 border-t border-slate-200 pt-5">
            <legend class="text-sm font-semibold uppercase tracking-wide text-slate-500">
              Medición y horario
            </legend>

            @if (isTimeRangeType()) {
              <div class="grid gap-4 sm:grid-cols-2">
                <div>
                  <label for="startTime" class="block text-sm font-medium text-slate-700">
                    Hora de inicio <span class="text-rose-600">*</span>
                  </label>
                  <input
                    id="startTime"
                    type="time"
                    formControlName="startTime"
                    class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                  />
                </div>
                <div>
                  <label for="endTime" class="block text-sm font-medium text-slate-700">
                    Hora de fin <span class="text-rose-600">*</span>
                  </label>
                  <input
                    id="endTime"
                    type="time"
                    formControlName="endTime"
                    class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                  />
                </div>
              </div>
              <p class="rounded-lg bg-slate-50 border border-slate-200 px-3.5 py-2.5 text-xs text-slate-600">
                El sistema desglosará automáticamente horas diurnas (06:00–19:00), horas nocturnas (19:00–06:00) y recargos de asueto o domingo al guardar.
              </p>
            } @else if (selectedType() === 'UNJUSTIFIED_ABSENCE') {
              <div class="flex flex-wrap gap-6">
                <label class="inline-flex items-center gap-2 text-sm text-slate-800 cursor-pointer">
                  <input type="radio" formControlName="quantity" [value]="0.5" class="accent-amber-500" />
                  Medio día (0.5)
                </label>
                <label class="inline-flex items-center gap-2 text-sm text-slate-800 cursor-pointer">
                  <input type="radio" formControlName="quantity" [value]="1" class="accent-amber-500" />
                  Día completo (1.0)
                </label>
              </div>
            } @else if (selectedType() === 'TARDINESS') {
              <div class="max-w-xs">
                <label for="tardinessMinutes" class="block text-sm font-medium text-slate-700">
                  Minutos de tardanza (1 a 480) <span class="text-rose-600">*</span>
                </label>
                <input
                  id="tardinessMinutes"
                  type="number"
                  min="1"
                  max="480"
                  step="1"
                  formControlName="quantity"
                  class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                />
              </div>
            } @else if (selectedType() === 'PAID_LEAVE' || selectedType() === 'UNPAID_LEAVE') {
              <div class="grid gap-4 sm:grid-cols-2">
                <div>
                  <span class="block text-sm font-medium text-slate-700 mb-2">Unidad</span>
                  <div class="flex gap-5">
                    <label class="inline-flex items-center gap-2 text-sm text-slate-800 cursor-pointer">
                      <input
                        type="radio"
                        formControlName="unit"
                        value="DAYS"
                        (change)="onLeaveUnitChange('DAYS')"
                        class="accent-amber-500"
                      />
                      Días (0.5 o 1.0)
                    </label>
                    <label class="inline-flex items-center gap-2 text-sm text-slate-800 cursor-pointer">
                      <input
                        type="radio"
                        formControlName="unit"
                        value="HOURS"
                        (change)="onLeaveUnitChange('HOURS')"
                        class="accent-amber-500"
                      />
                      Horas (hasta 8.0)
                    </label>
                  </div>
                </div>

                <div>
                  @if (selectedUnit() === 'DAYS') {
                    <span class="block text-sm font-medium text-slate-700 mb-2">Duración</span>
                    <div class="flex gap-5">
                      <label class="inline-flex items-center gap-2 text-sm text-slate-800 cursor-pointer">
                        <input type="radio" formControlName="quantity" [value]="0.5" class="accent-amber-500" />
                        Medio día (0.5)
                      </label>
                      <label class="inline-flex items-center gap-2 text-sm text-slate-800 cursor-pointer">
                        <input type="radio" formControlName="quantity" [value]="1" class="accent-amber-500" />
                        Día completo (1.0)
                      </label>
                    </div>
                  } @else {
                    <label for="leaveHours" class="block text-sm font-medium text-slate-700">
                      Cantidad de horas <span class="text-rose-600">*</span>
                    </label>
                    <input
                      id="leaveHours"
                      type="number"
                      min="0.25"
                      max="8"
                      step="0.25"
                      formControlName="quantity"
                      class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                    />
                  }
                </div>
              </div>
            } @else {
              <p class="rounded-lg bg-slate-50 border border-slate-200 px-3.5 py-2.5 text-xs text-slate-700">
                Esta novedad se registra automáticamente como <strong>1.0 día completo</strong> por cada fecha del periodo indicado.
              </p>

              @if (selectedType() === 'MEDICAL_INCAPACITY') {
                <div>
                  <label for="referenceDocument" class="block text-sm font-medium text-slate-700">
                    Número o referencia de constancia ISSS (opcional)
                  </label>
                  <input
                    id="referenceDocument"
                    type="text"
                    formControlName="referenceDocument"
                    maxlength="100"
                    placeholder="Ej. ISSS-2026-00412"
                    class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                  />
                </div>
              }
            }
          </fieldset>

          <div class="border-t border-slate-200 pt-5">
            <label for="notes" class="block text-sm font-medium text-slate-700">
              Observaciones (opcional)
            </label>
            <textarea
              id="notes"
              formControlName="notes"
              rows="3"
              maxlength="500"
              placeholder="Detalle operativo o contexto de la novedad"
              class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
            ></textarea>
          </div>

          <div class="flex items-center justify-end gap-3 border-t border-slate-200 pt-4">
            <a
              routerLink="/attendance"
              class="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              Cancelar
            </a>
            <button
              type="submit"
              [disabled]="saving() || Boolean(rangeValidationError())"
              class="rounded-lg bg-amber-500 px-5 py-2 text-sm font-semibold text-slate-950 shadow-2xs transition-colors hover:bg-amber-400 disabled:opacity-50"
            >
              {{ saving() ? 'Guardando...' : isEditMode() ? 'Guardar Cambios' : 'Registrar Novedad' }}
            </button>
          </div>
        </form>
      }
    </div>
  `,
})
export class AttendanceFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);
  private readonly employeeService = inject(EmployeeService);
  private readonly incidentService = inject(AttendanceIncidentService);

  readonly Boolean = Boolean;
  readonly id = input<string>();
  readonly isAdmin = this.authService.isAdmin;
  readonly isEditMode = computed(() => Boolean(this.id()));

  private readonly todayIso = new Date().toISOString().slice(0, 10);

  readonly employees = signal<EmployeeDetails[]>([]);
  readonly loadingEmployees = signal(false);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly selectedType = signal<IncidentType>('OVERTIME');
  readonly selectedUnit = signal<IncidentUnit>('DAYS');
  readonly startDateValue = signal(this.todayIso);
  readonly endDateValue = signal(this.todayIso);

  readonly isTimeRangeType = computed(
    () =>
      this.selectedType() === 'OVERTIME' ||
      this.selectedType() === 'HOLIDAY_OR_REST_DAY_WORK'
  );

  readonly isDateRangeMode = computed(
    () =>
      !this.isEditMode() &&
      (this.selectedType() === 'MEDICAL_INCAPACITY' || this.selectedType() === 'VACATION')
  );

  readonly rangeDaysCount = computed<number | null>(() => {
    if (!this.isDateRangeMode()) {
      return null;
    }
    const start = this.startDateValue();
    const end = this.endDateValue();
    if (!start || !end) {
      return null;
    }
    const startMs = Date.parse(`${start}T00:00:00Z`);
    const endMs = Date.parse(`${end}T00:00:00Z`);
    if (Number.isNaN(startMs) || Number.isNaN(endMs)) {
      return null;
    }
    return Math.floor((endMs - startMs) / 86_400_000) + 1;
  });

  readonly rangeValidationError = computed<string | null>(() => {
    if (!this.isDateRangeMode()) {
      return null;
    }
    const days = this.rangeDaysCount();
    if (days === null) {
      return 'Debe seleccionar fecha de inicio y fecha de fin.';
    }
    if (days < 1) {
      return 'La fecha de fin no puede ser anterior a la fecha de inicio.';
    }
    if (days > MAX_DATE_RANGE_DAYS) {
      return `El rango máximo permitido por registro es de ${MAX_DATE_RANGE_DAYS} días consecutivos.`;
    }
    return null;
  });

  readonly incidentTypes: { value: IncidentType; label: string }[] = (
    Object.keys(INCIDENT_TYPE_LABELS) as IncidentType[]
  ).map((value) => ({ value, label: INCIDENT_TYPE_LABELS[value] }));

  readonly form = this.fb.group({
    employeeId: ['', Validators.required],
    incidentDate: [this.todayIso, Validators.required],
    endDate: [this.todayIso],
    incidentType: ['OVERTIME' as IncidentType, Validators.required],
    unit: ['DAYS' as IncidentUnit],
    quantity: [1 as number | null],
    startTime: ['17:00'],
    endTime: ['19:00'],
    referenceDocument: [''],
    notes: [''],
  });

  ngOnInit(): void {
    this.loadingEmployees.set(true);
    this.employeeService.getEmployeesPage(0, 100).subscribe({
      next: (page) => {
        this.employees.set(page.content ?? []);
        this.loadingEmployees.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loadingEmployees.set(false);
        this.errorMessage.set(
          err.error?.message || 'No se pudo cargar el listado de empleados.'
        );
      },
    });

    const incidentId = this.id();
    if (incidentId) {
      this.loading.set(true);
      this.form.controls.employeeId.disable();
      this.incidentService.getById(incidentId).subscribe({
        next: (incident) => {
          this.selectedType.set(incident.incidentType);
          this.selectedUnit.set(incident.unit);
          this.startDateValue.set(incident.incidentDate);
          this.endDateValue.set(incident.incidentDate);
          this.form.patchValue({
            employeeId: incident.employeeId,
            incidentDate: incident.incidentDate,
            endDate: incident.incidentDate,
            incidentType: incident.incidentType,
            unit: incident.unit,
            quantity: incident.quantity,
            startTime: incident.startTime ? incident.startTime.slice(0, 5) : '',
            endTime: incident.endTime ? incident.endTime.slice(0, 5) : '',
            referenceDocument: incident.referenceDocument ?? '',
            notes: incident.notes ?? '',
          });
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.errorMessage.set(err.error?.message || 'No se pudo cargar la novedad.');
          this.loading.set(false);
        },
      });
    }
  }

  onStartDateChange(): void {
    const start = this.form.controls.incidentDate.value ?? '';
    this.startDateValue.set(start);
    const currentEnd = this.form.controls.endDate.value ?? '';
    if (!currentEnd || currentEnd < start) {
      this.form.controls.endDate.setValue(start);
      this.endDateValue.set(start);
    }
  }

  onEndDateChange(): void {
    this.endDateValue.set(this.form.controls.endDate.value ?? '');
  }

  onIncidentTypeChange(): void {
    const type = this.form.controls.incidentType.value ?? 'OVERTIME';
    this.selectedType.set(type);

    if (type === 'OVERTIME' || type === 'HOLIDAY_OR_REST_DAY_WORK') {
      this.form.patchValue({
        unit: 'HOURS',
        quantity: null,
        startTime: '17:00',
        endTime: '19:00',
        referenceDocument: '',
      });
    } else if (type === 'UNJUSTIFIED_ABSENCE') {
      this.selectedUnit.set('DAYS');
      this.form.patchValue({
        unit: 'DAYS',
        quantity: 1,
        startTime: '',
        endTime: '',
        referenceDocument: '',
      });
    } else if (type === 'TARDINESS') {
      this.selectedUnit.set('MINUTES');
      this.form.patchValue({
        unit: 'MINUTES',
        quantity: 15,
        startTime: '',
        endTime: '',
        referenceDocument: '',
      });
    } else if (type === 'PAID_LEAVE' || type === 'UNPAID_LEAVE') {
      this.selectedUnit.set('DAYS');
      this.form.patchValue({
        unit: 'DAYS',
        quantity: 1,
        startTime: '',
        endTime: '',
        referenceDocument: '',
      });
    } else {
      this.selectedUnit.set('DAYS');
      const start = this.form.controls.incidentDate.value || this.todayIso;
      this.startDateValue.set(start);
      if (!this.form.controls.endDate.value || this.form.controls.endDate.value < start) {
        this.form.controls.endDate.setValue(start);
      }
      this.endDateValue.set(this.form.controls.endDate.value || start);
      this.form.patchValue({ unit: 'DAYS', quantity: 1, startTime: '', endTime: '' });
    }
  }

  onLeaveUnitChange(unit: IncidentUnit): void {
    this.selectedUnit.set(unit);
    this.form.patchValue({ quantity: unit === 'DAYS' ? 1 : 2 });
  }

  onSubmit(): void {
    this.errorMessage.set(null);
    const raw = this.form.getRawValue();
    const type = raw.incidentType ?? 'OVERTIME';

    if (!raw.employeeId || !raw.incidentDate) {
      this.errorMessage.set('Debe seleccionar un empleado y una fecha válida.');
      return;
    }

    if (this.isDateRangeMode()) {
      const rangeErr = this.rangeValidationError();
      if (rangeErr) {
        this.errorMessage.set(rangeErr);
        return;
      }

      this.saving.set(true);
      this.incidentService
        .recordRange({
          employeeId: raw.employeeId,
          startDate: raw.incidentDate,
          endDate: raw.endDate || raw.incidentDate,
          incidentType: type as 'MEDICAL_INCAPACITY' | 'VACATION',
          referenceDocument:
            type === 'MEDICAL_INCAPACITY' ? raw.referenceDocument?.trim() || null : null,
          notes: raw.notes?.trim() || null,
        })
        .subscribe({
          next: () => {
            this.saving.set(false);
            this.router.navigate(['/attendance']);
          },
          error: (err: HttpErrorResponse) => {
            this.saving.set(false);
            this.errorMessage.set(
              err.error?.message || 'No se pudo registrar el rango de novedades.'
            );
          },
        });
      return;
    }

    const isTimeRange = type === 'OVERTIME' || type === 'HOLIDAY_OR_REST_DAY_WORK';
    const basePayload = {
      incidentDate: raw.incidentDate,
      incidentType: type,
      unit: isTimeRange ? ('HOURS' as IncidentUnit) : raw.unit,
      quantity: isTimeRange ? null : Number(raw.quantity),
      startTime: isTimeRange ? raw.startTime || null : null,
      endTime: isTimeRange ? raw.endTime || null : null,
      referenceDocument:
        type === 'MEDICAL_INCAPACITY' ? raw.referenceDocument?.trim() || null : null,
      notes: raw.notes?.trim() || null,
    };

    this.saving.set(true);
    const incidentId = this.id();
    const request$ = incidentId
      ? this.incidentService.update(incidentId, basePayload)
      : this.incidentService.record({
          employeeId: raw.employeeId,
          ...basePayload,
        });

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.router.navigate(['/attendance']);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.errorMessage.set(err.error?.message || 'No se pudo guardar la novedad.');
      },
    });
  }
}
