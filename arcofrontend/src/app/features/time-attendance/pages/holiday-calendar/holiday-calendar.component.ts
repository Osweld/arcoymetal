import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../../../core/auth/services/auth.service';
import { Holiday } from '../../models/attendance.model';
import { HolidayService } from '../../services/holiday.service';

@Component({
  selector: 'app-holiday-calendar',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">
            Calendario de Días de Asueto
          </h1>
          <p class="mt-1 text-sm text-slate-600">
            Asuetos nacionales, fechas móviles (como Semana Santa) y decretos especiales aplicables al cálculo horario.
          </p>
        </div>
        <a
          routerLink="/attendance"
          class="inline-flex items-center justify-center rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-semibold text-slate-700 shadow-2xs transition-colors hover:bg-slate-50"
        >
          Volver a Novedades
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

      @if (successMessage()) {
        <div
          role="status"
          class="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
        >
          {{ successMessage() }}
        </div>
      }

      <!-- Year Selector & Admin Form -->
      <div class="grid gap-6 lg:grid-cols-3">
        <!-- Holiday List -->
        <div class="lg:col-span-2 rounded-xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
          <div class="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 px-5 py-4">
            <h2 class="text-base font-semibold text-slate-900">
              Asuetos registrados ({{ selectedYear() }})
            </h2>
            <div class="flex items-center gap-2">
              <label for="holiday-year-select" class="text-xs font-medium text-slate-600">
                Año:
              </label>
              <select
                id="holiday-year-select"
                [value]="selectedYear()"
                (change)="onYearChange($event)"
                class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
              >
                @for (year of availableYears(); track year) {
                  <option [value]="year">{{ year }}</option>
                }
              </select>
            </div>
          </div>

          @if (loading()) {
            <div class="p-8 text-center text-sm text-slate-500">
              Cargando calendario de asuetos...
            </div>
          } @else if (holidays().length === 0) {
            <div class="p-8 text-center text-sm text-slate-500">
              No hay días de asueto registrados para el año {{ selectedYear() }}.
            </div>
          } @else {
            <div tabindex="0" role="region" aria-labelledby="holidays-table-caption" class="table-wrapper">
              <table style="--label-2: 'Nombre'; --label-3: 'Descripción'; --label-4: 'Acciones';">
                <caption id="holidays-table-caption" class="visually-hidden">
                  Listado de días de asueto del año {{ selectedYear() }}
                </caption>
                <thead class="bg-slate-100 text-left text-xs font-bold uppercase tracking-wider text-slate-600">
                  <tr>
                    <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Fecha</th>
                    <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Nombre</th>
                    <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Descripción</th>
                    @if (isAdmin()) {
                      <th scope="col" class="px-5 py-3.5 border-b border-slate-200 bg-slate-100">Acciones</th>
                    }
                  </tr>
                </thead>
                <tbody class="divide-y divide-slate-200 text-sm">
                  @for (holiday of holidays(); track holiday.id) {
                    <tr class="hover:bg-slate-50/80 transition-colors">
                      <th scope="row" class="px-5 py-4 text-left font-semibold text-slate-900 whitespace-nowrap">
                        {{ holiday.holidayDate }}
                      </th>
                      <td class="px-5 py-4 font-medium text-slate-800">{{ holiday.name }}</td>
                      <td class="px-5 py-4 text-slate-600">{{ holiday.description || '—' }}</td>
                      @if (isAdmin()) {
                        <td class="px-5 py-4 whitespace-nowrap">
                          <div class="flex items-center gap-2">
                            <button
                              type="button"
                              (click)="startEdit(holiday)"
                              class="rounded-md border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50"
                            >
                              Editar
                            </button>
                            <button
                              type="button"
                              (click)="deleteHoliday(holiday)"
                              class="rounded-md border border-rose-200 bg-rose-50 px-2.5 py-1 text-xs font-medium text-rose-700 hover:bg-rose-100"
                            >
                              Eliminar
                            </button>
                          </div>
                        </td>
                      }
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </div>

        <!-- Admin Form Panel -->
        @if (isAdmin()) {
          <div class="rounded-xl border border-slate-200 bg-white p-5 shadow-2xs h-fit">
            <h2 class="text-base font-semibold text-slate-900">
              {{ editingHolidayId() ? 'Editar Día de Asueto' : 'Registrar Día de Asueto' }}
            </h2>
            <p class="mt-1 text-xs text-slate-500">
              Solo los administradores pueden crear, modificar o eliminar fechas de asueto.
            </p>

            <form [formGroup]="form" (ngSubmit)="onSubmit()" novalidate class="mt-4 space-y-4">
              <div>
                <label for="holidayDate" class="block text-sm font-medium text-slate-700">
                  Fecha del asueto <span class="text-rose-600">*</span>
                </label>
                <input
                  id="holidayDate"
                  type="date"
                  formControlName="holidayDate"
                  class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                />
              </div>

              <div>
                <label for="holidayName" class="block text-sm font-medium text-slate-700">
                  Nombre del asueto <span class="text-rose-600">*</span>
                </label>
                <input
                  id="holidayName"
                  type="text"
                  formControlName="name"
                  placeholder="Ej. Viernes Santo, Día del Trabajo"
                  maxlength="120"
                  class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                />
              </div>

              <div>
                <label for="holidayDescription" class="block text-sm font-medium text-slate-700">
                  Descripción (opcional)
                </label>
                <textarea
                  id="holidayDescription"
                  formControlName="description"
                  rows="3"
                  maxlength="500"
                  placeholder="Referencia legal o decreto aplicable"
                  class="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
                ></textarea>
              </div>

              <div class="flex items-center gap-2 pt-2">
                <button
                  type="submit"
                  [disabled]="saving() || form.invalid"
                  class="flex-1 rounded-lg bg-amber-500 px-4 py-2 text-sm font-semibold text-slate-950 shadow-2xs transition-colors hover:bg-amber-400 disabled:opacity-50"
                >
                  {{ saving() ? 'Guardando...' : editingHolidayId() ? 'Guardar Cambios' : 'Registrar Asueto' }}
                </button>
                @if (editingHolidayId()) {
                  <button
                    type="button"
                    (click)="cancelEdit()"
                    class="rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                  >
                    Cancelar
                  </button>
                }
              </div>
            </form>
          </div>
        } @else {
          <div class="rounded-xl border border-slate-200 bg-slate-50 p-5 h-fit">
            <h2 class="text-sm font-semibold text-slate-800">Modo solo lectura</h2>
            <p class="mt-1 text-xs text-slate-600 leading-relaxed">
              Puedes consultar los días de asueto oficiales para verificar el registro de horas extra y trabajo en asueto. La administración del calendario está reservada a Administradores.
            </p>
          </div>
        }
      </div>
    </div>
  `,
})
export class HolidayCalendarComponent implements OnInit {
  private readonly holidayService = inject(HolidayService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly isAdmin = this.authService.isAdmin;
  readonly selectedYear = signal(new Date().getFullYear());
  readonly availableYears = computed(() => {
    const current = new Date().getFullYear();
    return [current - 1, current, current + 1, current + 2];
  });

  readonly holidays = signal<Holiday[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);
  readonly editingHolidayId = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    holidayDate: ['', Validators.required],
    name: ['', [Validators.required, Validators.maxLength(120)]],
    description: ['', Validators.maxLength(500)],
  });

  ngOnInit(): void {
    this.loadHolidays();
  }

  loadHolidays(): void {
    this.loading.set(true);
    this.errorMessage.set(null);
    this.holidayService.listHolidays(this.selectedYear()).subscribe({
      next: (items) => {
        this.holidays.set(items);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(err.error?.message || 'No se pudo cargar el calendario de asuetos.');
        this.loading.set(false);
      },
    });
  }

  onYearChange(event: Event): void {
    const value = Number((event.target as HTMLSelectElement).value);
    if (!Number.isNaN(value)) {
      this.selectedYear.set(value);
      this.loadHolidays();
    }
  }

  startEdit(holiday: Holiday): void {
    this.editingHolidayId.set(holiday.id);
    this.form.setValue({
      holidayDate: holiday.holidayDate,
      name: holiday.name,
      description: holiday.description ?? '',
    });
    this.errorMessage.set(null);
    this.successMessage.set(null);
  }

  cancelEdit(): void {
    this.editingHolidayId.set(null);
    this.form.reset({ holidayDate: '', name: '', description: '' });
  }

  onSubmit(): void {
    if (this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    const payload = {
      holidayDate: this.form.controls.holidayDate.value,
      name: this.form.controls.name.value.trim(),
      description: this.form.controls.description.value.trim() || null,
    };

    const editingId = this.editingHolidayId();
    const request$ = editingId
      ? this.holidayService.updateHoliday(editingId, payload)
      : this.holidayService.createHoliday(payload);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.successMessage.set(
          editingId
            ? 'Día de asueto actualizado correctamente.'
            : 'Día de asueto registrado correctamente.'
        );
        this.cancelEdit();
        const yearOfDate = Number(payload.holidayDate.slice(0, 4));
        if (!Number.isNaN(yearOfDate)) {
          this.selectedYear.set(yearOfDate);
        }
        this.loadHolidays();
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.errorMessage.set(err.error?.message || 'No se pudo guardar el día de asueto.');
      },
    });
  }

  deleteHoliday(holiday: Holiday): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.holidayService.deleteHoliday(holiday.id).subscribe({
      next: () => {
        this.successMessage.set(`Se eliminó el asueto "${holiday.name}".`);
        if (this.editingHolidayId() === holiday.id) {
          this.cancelEdit();
        }
        this.loadHolidays();
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(err.error?.message || 'No se pudo eliminar el día de asueto.');
      },
    });
  }
}
