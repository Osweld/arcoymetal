import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { PayrollService } from '../../services/payroll.service';

type BiweeklyHalf = 'FIRST' | 'SECOND';

@Component({
  selector: 'app-payroll-form',
  imports: [ReactiveFormsModule, FormsModule, RouterLink],
  template: `
    <div class="mx-auto max-w-2xl space-y-6">
      <div class="flex items-center justify-between gap-4">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">Nueva Planilla Quincenal en Borrador</h1>
          <p class="mt-1 text-sm text-slate-600">
            Selecciona el mes, año y tramo quincenal para autocompletar las fechas y descripción. Puedes ajustarlas si el cierre lo requiere.
          </p>
        </div>
        <a
          routerLink="/payroll"
          class="shrink-0 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
        >
          Volver
        </a>
      </div>

      @if (errorMessage()) {
        <div role="alert" class="rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800">
          {{ errorMessage() }}
        </div>
      }

      <form
        [formGroup]="form"
        (ngSubmit)="onSubmit()"
        novalidate
        class="rounded-xl border border-slate-200 bg-white p-6 shadow-2xs space-y-6"
      >
        <!-- Biweekly Period Preset Selector -->
        <div class="rounded-xl border border-amber-200 bg-amber-50/40 p-4 space-y-4">
          <div class="flex flex-wrap items-center justify-between gap-2">
            <span class="text-sm font-semibold text-slate-900">Configuración Rápida de Quincena</span>
            <span class="rounded-full bg-amber-100 px-2.5 py-0.5 text-[11px] font-semibold text-amber-900">
              Planilla Quincenal &bull; Techo ISSS $500.00
            </span>
          </div>

          <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label for="preset-month" class="block text-xs font-semibold uppercase tracking-wide text-slate-700">
                Mes
              </label>
              <select
                id="preset-month"
                [ngModel]="selectedMonth()"
                [ngModelOptions]="{ standalone: true }"
                (ngModelChange)="onMonthChange($event)"
                class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
              >
                @for (m of months; track m.value) {
                  <option [ngValue]="m.value">{{ m.label }}</option>
                }
              </select>
            </div>

            <div>
              <label for="preset-year" class="block text-xs font-semibold uppercase tracking-wide text-slate-700">
                Año
              </label>
              <input
                id="preset-year"
                type="number"
                min="2020"
                max="2100"
                [ngModel]="selectedYear()"
                [ngModelOptions]="{ standalone: true }"
                (ngModelChange)="onYearChange($event)"
                class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
              />
            </div>
          </div>

          <fieldset class="space-y-2">
            <legend class="text-xs font-semibold uppercase tracking-wide text-slate-700">
              Tramo quincenal
            </legend>
            <div class="grid grid-cols-1 gap-3 sm:grid-cols-2">
              <label
                class="flex cursor-pointer items-center gap-3 rounded-lg border bg-white p-3 transition-colors"
                [class.border-amber-500]="selectedHalf() === 'FIRST'"
                [class.ring-1]="selectedHalf() === 'FIRST'"
                [class.ring-amber-400]="selectedHalf() === 'FIRST'"
                [class.border-slate-200]="selectedHalf() !== 'FIRST'"
              >
                <input
                  type="radio"
                  name="biweeklyHalf"
                  value="FIRST"
                  [checked]="selectedHalf() === 'FIRST'"
                  (change)="onHalfChange('FIRST')"
                  class="h-4 w-4 accent-amber-500"
                />
                <div>
                  <span class="block text-sm font-semibold text-slate-900">1.ª Quincena</span>
                  <span class="block text-xs text-slate-500">Del día 1 al 15 del mes</span>
                </div>
              </label>

              <label
                class="flex cursor-pointer items-center gap-3 rounded-lg border bg-white p-3 transition-colors"
                [class.border-amber-500]="selectedHalf() === 'SECOND'"
                [class.ring-1]="selectedHalf() === 'SECOND'"
                [class.ring-amber-400]="selectedHalf() === 'SECOND'"
                [class.border-slate-200]="selectedHalf() !== 'SECOND'"
              >
                <input
                  type="radio"
                  name="biweeklyHalf"
                  value="SECOND"
                  [checked]="selectedHalf() === 'SECOND'"
                  (change)="onHalfChange('SECOND')"
                  class="h-4 w-4 accent-amber-500"
                />
                <div>
                  <span class="block text-sm font-semibold text-slate-900">2.ª Quincena</span>
                  <span class="block text-xs text-slate-500">Del día 16 al último día del mes</span>
                </div>
              </label>
            </div>
          </fieldset>
        </div>

        <!-- Editable Dates -->
        <fieldset class="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <legend class="sr-only">Rango de fechas del periodo</legend>

          <div>
            <label for="periodStart" class="block text-sm font-semibold text-slate-800">
              Fecha de inicio <span class="text-rose-600">*</span>
            </label>
            <input
              id="periodStart"
              type="date"
              formControlName="periodStart"
              aria-describedby="periodStart-error"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            />
            @if (form.controls.periodStart.touched && form.controls.periodStart.invalid) {
              <p id="periodStart-error" role="alert" class="mt-1 text-xs text-rose-600">
                La fecha de inicio es obligatoria.
              </p>
            }
          </div>

          <div>
            <label for="periodEnd" class="block text-sm font-semibold text-slate-800">
              Fecha de fin <span class="text-rose-600">*</span>
            </label>
            <input
              id="periodEnd"
              type="date"
              formControlName="periodEnd"
              aria-describedby="periodEnd-error"
              class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
            />
            @if (form.controls.periodEnd.touched && form.controls.periodEnd.invalid) {
              <p id="periodEnd-error" role="alert" class="mt-1 text-xs text-rose-600">
                La fecha de fin es obligatoria.
              </p>
            }
          </div>
        </fieldset>

        @if (dateRangeInvalid()) {
          <p role="alert" class="text-xs font-medium text-rose-600">
            La fecha de inicio no puede ser posterior a la fecha de fin.
          </p>
        }

        <div>
          <label for="description" class="block text-sm font-semibold text-slate-800">
            Descripción <span class="text-rose-600">*</span>
          </label>
          <input
            id="description"
            type="text"
            maxlength="200"
            placeholder="Ej. Planilla 12/2026 - 1.ª Quincena"
            formControlName="description"
            aria-describedby="description-error"
            class="mt-1.5 block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/30"
          />
          @if (form.controls.description.touched && form.controls.description.invalid) {
            <p id="description-error" role="alert" class="mt-1 text-xs text-rose-600">
              Ingresa una descripción clara para identificar la planilla (máx. 200 caracteres).
            </p>
          }
        </div>

        <div class="rounded-lg border border-slate-200 bg-slate-50 p-3.5 text-xs text-slate-600">
          La planilla se abrirá en estado <strong>Borrador</strong>. Incluirá salarios prorrateados,
          novedades aprobadas, adelantos salariales pendientes y retenciones de ley (ISSS, AFP e ISR quincenal).
        </div>

        <div class="flex items-center justify-end gap-3 border-t border-slate-200 pt-4">
          <a
            routerLink="/payroll"
            class="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Cancelar
          </a>
          <button
            type="submit"
            [disabled]="submitting()"
            class="inline-flex items-center gap-2 rounded-lg bg-amber-500 px-5 py-2 text-sm font-semibold text-slate-950 shadow-xs transition-colors hover:bg-amber-400 disabled:opacity-50"
          >
            @if (submitting()) {
              Calculando borrador...
            } @else {
              Crear Borrador Quincenal
            }
          </button>
        </div>
      </form>
    </div>
  `,
})
export class PayrollFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly payrollService = inject(PayrollService);
  private readonly router = inject(Router);

  readonly months = [
    { value: 1, label: '01 — Enero' },
    { value: 2, label: '02 — Febrero' },
    { value: 3, label: '03 — Marzo' },
    { value: 4, label: '04 — Abril' },
    { value: 5, label: '05 — Mayo' },
    { value: 6, label: '06 — Junio' },
    { value: 7, label: '07 — Julio' },
    { value: 8, label: '08 — Agosto' },
    { value: 9, label: '09 — Septiembre' },
    { value: 10, label: '10 — Octubre' },
    { value: 11, label: '11 — Noviembre' },
    { value: 12, label: '12 — Diciembre' },
  ];

  private readonly now = new Date();
  readonly selectedMonth = signal(this.now.getMonth() + 1);
  readonly selectedYear = signal(this.now.getFullYear());
  readonly selectedHalf = signal<BiweeklyHalf>(this.now.getDate() <= 15 ? 'FIRST' : 'SECOND');

  readonly submitting = signal(false);
  readonly errorMessage = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    periodStart: this.fb.nonNullable.control('', Validators.required),
    periodEnd: this.fb.nonNullable.control('', Validators.required),
    description: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(200)]),
  });

  constructor() {
    this.applyBiweeklyPreset();
  }

  onMonthChange(month: number): void {
    this.selectedMonth.set(Number(month));
    this.applyBiweeklyPreset();
  }

  onYearChange(year: number | string): void {
    const parsed = Number(year);
    if (Number.isFinite(parsed) && parsed >= 2020 && parsed <= 2100) {
      this.selectedYear.set(parsed);
      this.applyBiweeklyPreset();
    }
  }

  onHalfChange(half: BiweeklyHalf): void {
    this.selectedHalf.set(half);
    this.applyBiweeklyPreset();
  }

  dateRangeInvalid(): boolean {
    const { periodStart, periodEnd } = this.form.getRawValue();
    return Boolean(periodStart && periodEnd && periodStart > periodEnd);
  }

  onSubmit(): void {
    this.errorMessage.set(null);
    if (this.form.invalid || this.dateRangeInvalid()) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    const value = this.form.getRawValue();

    this.payrollService
      .create({
        frequency: 'BIWEEKLY',
        periodStart: value.periodStart,
        periodEnd: value.periodEnd,
        description: value.description.trim(),
      })
      .subscribe({
        next: (created) => {
          this.submitting.set(false);
          this.router.navigate(['/payroll', created.id]);
        },
        error: (err) => {
          this.errorMessage.set(
            err?.error?.message ?? 'No fue posible crear la planilla. Verifica que el periodo no se solape.'
          );
          this.submitting.set(false);
        },
      });
  }

  private applyBiweeklyPreset(): void {
    const year = this.selectedYear();
    const month = this.selectedMonth();
    const half = this.selectedHalf();
    const mm = String(month).padStart(2, '0');
    const lastDay = new Date(year, month, 0).getDate();

    const periodStart = half === 'FIRST' ? `${year}-${mm}-01` : `${year}-${mm}-16`;
    const periodEnd =
      half === 'FIRST'
        ? `${year}-${mm}-15`
        : `${year}-${mm}-${String(lastDay).padStart(2, '0')}`;
    const halfLabel = half === 'FIRST' ? '1.ª Quincena' : '2.ª Quincena';
    const description = `Planilla ${mm}/${year} - ${halfLabel}`;

    this.form.patchValue({ periodStart, periodEnd, description });
  }
}
