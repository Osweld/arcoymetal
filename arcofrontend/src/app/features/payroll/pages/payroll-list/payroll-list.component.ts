import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  PAYROLL_FREQUENCY_LABELS,
  PAYROLL_STATUS_LABELS,
  PayrollFrequency,
  PayrollRunSummary,
  PayrollStatus,
} from '../../models/payroll.model';
import { PayrollService } from '../../services/payroll.service';

@Component({
  selector: 'app-payroll-list',
  imports: [RouterLink, FormsModule, CurrencyPipe, DatePipe],
  template: `
    <div class="space-y-6">
      <!-- Page Header -->
      <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">Planillas Quincenales y Boletas</h1>
          <p class="mt-1 text-sm text-slate-600">
            Cálculo de planilla quincenal, adelantos salariales y retenciones de ley de El Salvador.
          </p>
        </div>
        <div class="flex flex-wrap items-center gap-2.5">
          <a
            routerLink="/payroll/advances"
            class="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-slate-800 shadow-2xs transition-colors hover:bg-slate-50"
          >
            Adelantos Salariales
          </a>
          <a
            routerLink="/payroll/new"
            class="inline-flex items-center justify-center gap-2 rounded-lg bg-amber-500 px-4 py-2.5 text-sm font-semibold text-slate-950 shadow-xs transition-colors hover:bg-amber-400 focus:outline-none focus:ring-2 focus:ring-amber-500 focus:ring-offset-2"
          >
            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" />
            </svg>
            Nueva Planilla
          </a>
        </div>
      </div>

      <!-- Filters Card -->
      <section
        aria-label="Filtros de planillas"
        class="rounded-xl border border-slate-200 bg-white p-4 shadow-2xs"
      >
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <div>
            <label for="filter-status" class="block text-xs font-semibold uppercase tracking-wide text-slate-600">
              Estado
            </label>
            <select
              id="filter-status"
              [ngModel]="statusFilter()"
              (ngModelChange)="onStatusChange($event)"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            >
              <option value="">Todos los estados</option>
              <option value="DRAFT">Borrador</option>
              <option value="FINALIZED">Finalizada</option>
            </select>
          </div>

          <div>
            <label for="filter-year" class="block text-xs font-semibold uppercase tracking-wide text-slate-600">
              Año
            </label>
            <input
              id="filter-year"
              type="number"
              min="2020"
              max="2100"
              placeholder="Ej. 2026"
              [ngModel]="yearFilter()"
              (ngModelChange)="onYearChange($event)"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            />
          </div>

          <div class="flex items-end">
            <button
              type="button"
              (click)="clearFilters()"
              class="w-full rounded-lg border border-slate-300 bg-slate-50 px-3 py-2 text-sm font-medium text-slate-700 transition-colors hover:bg-slate-100"
            >
              Limpiar filtros
            </button>
          </div>
        </div>
      </section>

      <!-- Error Alert -->
      @if (errorMessage()) {
        <div role="alert" class="rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800">
          {{ errorMessage() }}
        </div>
      }

      <!-- Table Card -->
      <section class="rounded-xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        @if (loading()) {
          <div class="p-12 text-center text-sm text-slate-500">Cargando planillas...</div>
        } @else if (runs().length === 0) {
          <div class="p-12 text-center">
            <p class="text-sm font-medium text-slate-900">No se encontraron planillas registradas.</p>
            <p class="mt-1 text-xs text-slate-500">
              Crea una nueva planilla en borrador para calcular automáticamente salarios, novedades y retenciones.
            </p>
            <a
              routerLink="/payroll/new"
              class="mt-4 inline-flex items-center rounded-lg bg-amber-500 px-4 py-2 text-sm font-semibold text-slate-950 hover:bg-amber-400"
            >
              Crear primera planilla
            </a>
          </div>
        } @else {
          <div tabindex="0" role="region" aria-labelledby="payroll-list-caption" class="table-wrapper">
            <table
              style="--label-2: 'Periodo'; --label-3: 'Estado'; --label-4: 'Empleados'; --label-5: 'Líquido a Pagar'; --label-6: 'Acciones';"
            >
              <caption id="payroll-list-caption" class="visually-hidden">
                Listado de planillas de pago
              </caption>
              <thead>
                <tr>
                  <th scope="col">Planilla</th>
                  <th scope="col">Periodo</th>
                  <th scope="col">Estado</th>
                  <th scope="col" class="text-right">Empleados</th>
                  <th scope="col" class="text-right">Líquido a Pagar</th>
                  <th scope="col" class="text-right">Acciones</th>
                </tr>
              </thead>
              <tbody>
                @for (run of runs(); track run.id) {
                  <tr>
                    <th scope="row">
                      <div class="font-semibold text-slate-900">{{ run.description }}</div>
                      <div class="text-xs text-slate-500">
                        {{ frequencyLabels[run.frequency] }} &bull; Calculada:
                        {{ run.lastCalculatedAt | date: 'dd/MM/yyyy HH:mm' }}
                      </div>
                    </th>
                    <td>
                      <span class="font-mono text-xs text-slate-700">
                        {{ run.periodStart }} a {{ run.periodEnd }}
                      </span>
                    </td>
                    <td>
                      @if (run.status === 'FINALIZED') {
                        <span
                          class="inline-flex items-center rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700"
                        >
                          {{ statusLabels[run.status] }}
                        </span>
                      } @else {
                        <span
                          class="inline-flex items-center rounded-full border border-amber-200 bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-800"
                        >
                          {{ statusLabels[run.status] }}
                        </span>
                      }
                    </td>
                    <td class="text-right font-medium text-slate-800">{{ run.employeeCount }}</td>
                    <td class="text-right font-semibold text-slate-900">
                      {{ run.totalNet | currency: 'USD' : 'symbol' : '1.2-2' }}
                    </td>
                    <td class="text-right">
                      <a
                        [routerLink]="['/payroll', run.id]"
                        class="inline-flex items-center rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-800 transition-colors hover:bg-slate-50"
                      >
                        Ver detalle
                      </a>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>

          <!-- Pagination -->
          @if (totalPages() > 1) {
            <div class="flex items-center justify-between border-t border-slate-200 bg-slate-50 px-4 py-3 text-xs text-slate-600">
              <span>
                Página {{ currentPage() + 1 }} de {{ totalPages() }} ({{ totalElements() }} planillas)
              </span>
              <div class="flex items-center gap-2">
                <button
                  type="button"
                  [disabled]="!hasPrevious()"
                  (click)="goToPage(currentPage() - 1)"
                  class="rounded-md border border-slate-300 bg-white px-3 py-1.5 font-medium text-slate-700 disabled:opacity-40 hover:bg-slate-100"
                >
                  Anterior
                </button>
                <button
                  type="button"
                  [disabled]="!hasNext()"
                  (click)="goToPage(currentPage() + 1)"
                  class="rounded-md border border-slate-300 bg-white px-3 py-1.5 font-medium text-slate-700 disabled:opacity-40 hover:bg-slate-100"
                >
                  Siguiente
                </button>
              </div>
            </div>
          }
        }
      </section>
    </div>
  `,
})
export class PayrollListComponent implements OnInit {
  private readonly payrollService = inject(PayrollService);

  readonly statusLabels = PAYROLL_STATUS_LABELS;
  readonly frequencyLabels = PAYROLL_FREQUENCY_LABELS;

  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly runs = signal<PayrollRunSummary[]>([]);
  readonly currentPage = signal(0);
  readonly totalPages = signal(0);
  readonly totalElements = signal(0);
  readonly hasNext = signal(false);
  readonly hasPrevious = signal(false);

  readonly statusFilter = signal<PayrollStatus | ''>('');
  readonly frequencyFilter = signal<PayrollFrequency | ''>('');
  readonly yearFilter = signal<number | null>(null);

  ngOnInit(): void {
    this.loadRuns(0);
  }

  onStatusChange(value: PayrollStatus | ''): void {
    this.statusFilter.set(value);
    this.loadRuns(0);
  }

  onFrequencyChange(value: PayrollFrequency | ''): void {
    this.frequencyFilter.set(value);
    this.loadRuns(0);
  }

  onYearChange(value: string | number | null): void {
    const parsed = value === '' || value === null ? null : Number(value);
    this.yearFilter.set(Number.isFinite(parsed) && parsed && parsed >= 2020 ? parsed : null);
    this.loadRuns(0);
  }

  clearFilters(): void {
    this.statusFilter.set('');
    this.frequencyFilter.set('');
    this.yearFilter.set(null);
    this.loadRuns(0);
  }

  goToPage(page: number): void {
    this.loadRuns(page);
  }

  private loadRuns(page: number): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.payrollService
      .list(page, 15, {
        status: this.statusFilter(),
        frequency: this.frequencyFilter(),
        year: this.yearFilter(),
      })
      .subscribe({
        next: (response) => {
          this.runs.set(response.content);
          this.currentPage.set(response.page);
          this.totalPages.set(response.totalPages);
          this.totalElements.set(response.totalElements);
          this.hasNext.set(response.hasNext);
          this.hasPrevious.set(response.hasPrevious);
          this.loading.set(false);
        },
        error: (err) => {
          this.errorMessage.set(
            err?.error?.message ?? 'No fue posible cargar el listado de planillas.'
          );
          this.loading.set(false);
        },
      });
  }
}
