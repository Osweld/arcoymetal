import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { getLocalIsoDate } from '../../../../shared/utils/date.utils';
import { EmployeeDetails } from '../../../employee/models/employee.model';
import { EmployeeService } from '../../../employee/services/employee.service';
import {
  SALARY_ADVANCE_STATUS_LABELS,
  SalaryAdvance,
  SalaryAdvanceStatus,
} from '../../models/payroll.model';
import { PayrollService } from '../../services/payroll.service';

@Component({
  selector: 'app-salary-advances',
  imports: [ReactiveFormsModule, FormsModule, RouterLink, CurrencyPipe],
  template: `
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <a
            routerLink="/payroll"
            class="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-600 hover:text-slate-900"
          >
            &larr; Volver a Planillas
          </a>
          <h1 class="mt-1 text-2xl font-bold tracking-tight text-slate-900">Adelantos Salariales</h1>
          <p class="mt-1 text-sm text-slate-600">
            Los adelantos pendientes se descuentan automáticamente al calcular la quincena, después de ISSS, AFP e ISR, y quedan bloqueados al finalizar la planilla.
          </p>
        </div>
      </div>

      @if (successMessage()) {
        <div role="status" class="rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-800">
          {{ successMessage() }}
        </div>
      }
      @if (errorMessage()) {
        <div role="alert" class="rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800">
          {{ errorMessage() }}
        </div>
      }

      <!-- New Advance Form -->
      <form
        [formGroup]="form"
        (ngSubmit)="onSubmit()"
        novalidate
        class="rounded-xl border border-slate-200 bg-white p-5 shadow-2xs space-y-4"
      >
        <h2 class="text-base font-semibold text-slate-900">Registrar Nuevo Adelanto</h2>

        <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <div class="sm:col-span-2 lg:col-span-1">
            <label for="adv-employee" class="block text-xs font-semibold uppercase tracking-wide text-slate-700">
              Empleado <span class="text-rose-600">*</span>
            </label>
            <select
              id="adv-employee"
              formControlName="employeeId"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            >
              <option value="">Selecciona un empleado...</option>
              @for (emp of employees(); track emp.employeeId) {
                <option [value]="emp.employeeId">{{ emp.firstName }} {{ emp.lastName }} ({{ emp.dui }})</option>
              }
            </select>
          </div>

          <div>
            <label for="adv-date" class="block text-xs font-semibold uppercase tracking-wide text-slate-700">
              Fecha del adelanto <span class="text-rose-600">*</span>
            </label>
            <input
              id="adv-date"
              type="date"
              formControlName="advanceDate"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            />
          </div>

          <div>
            <label for="adv-amount" class="block text-xs font-semibold uppercase tracking-wide text-slate-700">
              Monto (USD) <span class="text-rose-600">*</span>
            </label>
            <input
              id="adv-amount"
              type="number"
              step="0.01"
              min="0.01"
              placeholder="Ej. 50.00"
              formControlName="amount"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            />
          </div>

          <div>
            <label for="adv-notes" class="block text-xs font-semibold uppercase tracking-wide text-slate-700">
              Observación (opcional)
            </label>
            <input
              id="adv-notes"
              type="text"
              maxlength="300"
              placeholder="Ej. Vale de caja #14"
              formControlName="notes"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            />
          </div>
        </div>

        <div class="flex justify-end">
          <button
            type="submit"
            [disabled]="submitting()"
            class="inline-flex items-center gap-2 rounded-lg bg-amber-500 px-4 py-2 text-sm font-semibold text-slate-950 shadow-xs transition-colors hover:bg-amber-400 disabled:opacity-50"
          >
            @if (submitting()) {
              Registrando...
            } @else {
              Registrar Adelanto
            }
          </button>
        </div>
      </form>

      <!-- Filter + Table -->
      <section class="rounded-xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="flex flex-col gap-3 border-b border-slate-200 px-4 py-3.5 sm:flex-row sm:items-center sm:justify-between">
          <h2 class="text-base font-semibold text-slate-900">Historial de Adelantos</h2>
          <div class="flex items-center gap-2">
            <label for="adv-status-filter" class="text-xs font-semibold text-slate-600">Estado:</label>
            <select
              id="adv-status-filter"
              [ngModel]="statusFilter()"
              (ngModelChange)="onStatusFilterChange($event)"
              class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-800 focus:border-amber-500 focus:outline-none"
            >
              <option value="">Todos</option>
              <option value="PENDING">Pendientes</option>
              <option value="APPLIED">Descontados</option>
              <option value="CANCELLED">Anulados</option>
            </select>
          </div>
        </div>

        @if (loading()) {
          <div class="p-10 text-center text-sm text-slate-500">Cargando adelantos...</div>
        } @else if (advances().length === 0) {
          <div class="p-10 text-center text-sm text-slate-500">
            No hay adelantos salariales registrados para el filtro seleccionado.
          </div>
        } @else {
          <div tabindex="0" role="region" aria-labelledby="advances-table-caption" class="table-wrapper">
            <table
              style="--label-2: 'Fecha'; --label-3: 'Monto'; --label-4: 'Estado'; --label-5: 'Detalle'; --label-6: 'Acciones';"
            >
              <caption id="advances-table-caption" class="visually-hidden">
                Listado de adelantos salariales
              </caption>
              <thead>
                <tr>
                  <th scope="col">Empleado</th>
                  <th scope="col">Fecha</th>
                  <th scope="col" class="text-right">Monto</th>
                  <th scope="col">Estado</th>
                  <th scope="col">Detalle</th>
                  <th scope="col" class="text-right">Acciones</th>
                </tr>
              </thead>
              <tbody>
                @for (adv of advances(); track adv.id) {
                  <tr>
                    <th scope="row">
                      <div class="font-semibold text-slate-900">{{ adv.employeeFullName }}</div>
                      @if (adv.employeeDui) {
                        <div class="text-xs text-slate-500">DUI: {{ adv.employeeDui }}</div>
                      }
                    </th>
                    <td class="font-mono text-xs text-slate-700 whitespace-nowrap">{{ adv.advanceDate }}</td>
                    <td class="text-right font-semibold text-slate-900 whitespace-nowrap">
                      {{ adv.amount | currency: 'USD' : 'symbol' : '1.2-2' }}
                    </td>
                    <td class="whitespace-nowrap">
                      @if (adv.status === 'PENDING') {
                        <span class="inline-flex rounded-full border border-amber-200 bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-800">
                          {{ statusLabels[adv.status] }}
                        </span>
                      } @else if (adv.status === 'APPLIED') {
                        <span class="inline-flex rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
                          {{ statusLabels[adv.status] }}
                        </span>
                      } @else {
                        <span class="inline-flex rounded-full border border-slate-200 bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-600">
                          {{ statusLabels[adv.status] }}
                        </span>
                      }
                    </td>
                    <td class="text-xs text-slate-600">
                      <div>{{ adv.notes || '—' }}</div>
                      @if (adv.status === 'APPLIED' && adv.appliedAmount !== null) {
                        <div class="text-emerald-700 font-medium">
                          Descontado: {{ adv.appliedAmount | currency: 'USD' : 'symbol' : '1.2-2' }}
                        </div>
                      }
                      @if (adv.status === 'CANCELLED' && adv.cancellationReason) {
                        <div class="text-rose-700">Motivo: {{ adv.cancellationReason }}</div>
                      }
                    </td>
                    <td class="text-right whitespace-nowrap">
                      @if (adv.status === 'PENDING') {
                        <button
                          type="button"
                          [disabled]="cancellingId() === adv.id"
                          (click)="cancelAdvance(adv)"
                          class="rounded-lg border border-rose-300 bg-white px-3 py-1.5 text-xs font-semibold text-rose-700 transition-colors hover:bg-rose-50 disabled:opacity-50"
                        >
                          @if (cancellingId() === adv.id) {
                            Anulando...
                          } @else {
                            Anular
                          }
                        </button>
                      } @else if (adv.status === 'APPLIED' && adv.appliedPayrollRunId) {
                        <a
                          [routerLink]="['/payroll', adv.appliedPayrollRunId]"
                          class="inline-flex rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-800 hover:bg-slate-50"
                        >
                          Ver planilla
                        </a>
                      } @else {
                        <span class="text-xs text-slate-400">—</span>
                      }
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </section>
    </div>
  `,
})
export class SalaryAdvancesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly payrollService = inject(PayrollService);
  private readonly employeeService = inject(EmployeeService);

  readonly statusLabels = SALARY_ADVANCE_STATUS_LABELS;

  readonly employees = signal<EmployeeDetails[]>([]);
  readonly advances = signal<SalaryAdvance[]>([]);
  readonly loading = signal(true);
  readonly submitting = signal(false);
  readonly cancellingId = signal<string | null>(null);
  readonly statusFilter = signal<SalaryAdvanceStatus | ''>('');
  readonly errorMessage = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    employeeId: this.fb.nonNullable.control('', Validators.required),
    advanceDate: this.fb.nonNullable.control(getLocalIsoDate(), Validators.required),
    amount: this.fb.nonNullable.control<number | null>(null, [
      Validators.required,
      Validators.min(0.01),
    ]),
    notes: this.fb.nonNullable.control('', Validators.maxLength(300)),
  });

  ngOnInit(): void {
    this.loadEmployees();
    this.loadAdvances();
  }

  onStatusFilterChange(status: SalaryAdvanceStatus | ''): void {
    this.statusFilter.set(status);
    this.loadAdvances();
  }

  onSubmit(): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    if (!value.amount || value.amount <= 0) {
      return;
    }

    this.submitting.set(true);
    this.payrollService
      .createAdvance({
        employeeId: value.employeeId,
        advanceDate: value.advanceDate,
        amount: Number(value.amount),
        notes: value.notes.trim() || null,
      })
      .subscribe({
        next: () => {
          this.submitting.set(false);
          this.successMessage.set(
            'Adelanto salarial registrado en estado Pendiente. Se descontará automáticamente al recalcular la quincena.'
          );
          this.form.patchValue({ amount: null, notes: '' });
          this.loadAdvances();
        },
        error: (err) => {
          this.errorMessage.set(
            err?.error?.message ?? 'No fue posible registrar el adelanto salarial.'
          );
          this.submitting.set(false);
        },
      });
  }

  cancelAdvance(advance: SalaryAdvance): void {
    this.cancellingId.set(advance.id);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.payrollService.cancelAdvance(advance.id, 'Anulado por administración').subscribe({
      next: () => {
        this.cancellingId.set(null);
        this.successMessage.set('Adelanto salarial anulado correctamente.');
        this.loadAdvances();
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message ?? 'No fue posible anular el adelanto.');
        this.cancellingId.set(null);
      },
    });
  }

  private loadEmployees(): void {
    this.employeeService.getEmployeesPage(0, 200).subscribe({
      next: (page) => this.employees.set(page.content),
      error: () => {
        // Non-blocking; error shown if user tries to submit
      },
    });
  }

  private loadAdvances(): void {
    this.loading.set(true);
    this.payrollService.listAdvances(0, 50, { status: this.statusFilter() }).subscribe({
      next: (page) => {
        this.advances.set(page.content);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message ?? 'No fue posible cargar los adelantos salariales.');
        this.loading.set(false);
      },
    });
  }
}
