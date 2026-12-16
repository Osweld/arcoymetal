import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import {
  PAYROLL_CONTRACT_LABELS,
  PAYROLL_FREQUENCY_LABELS,
  PAYROLL_LINE_TYPE_LABELS,
  PAYROLL_STATUS_LABELS,
  PAYROLL_UNIT_LABELS,
  PENSION_INSTITUTION_LABELS,
  PayrollItemDetail,
  PayrollItemSummary,
  PayrollLineItem,
  PayrollLineType,
  PayrollRunDetail,
} from '../../models/payroll.model';
import { PayrollService } from '../../services/payroll.service';

@Component({
  selector: 'app-payroll-detail',
  imports: [RouterLink, CurrencyPipe, DatePipe],
  template: `
    <div class="space-y-6">
      <!-- Top Bar -->
      <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <a
            routerLink="/payroll"
            class="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-600 hover:text-slate-900"
          >
            &larr; Volver al listado de planillas
          </a>

          @if (run(); as currentRun) {
            <div class="mt-2 flex flex-wrap items-center gap-3">
              <h1 class="text-2xl font-bold tracking-tight text-slate-900">
                {{ currentRun.description }}
              </h1>
              @if (currentRun.status === 'FINALIZED') {
                <span
                  class="inline-flex items-center rounded-full border border-emerald-200 bg-emerald-50 px-3 py-0.5 text-xs font-semibold text-emerald-700"
                >
                  {{ statusLabels[currentRun.status] }}
                </span>
              } @else {
                <span
                  class="inline-flex items-center rounded-full border border-amber-200 bg-amber-50 px-3 py-0.5 text-xs font-semibold text-amber-800"
                >
                  {{ statusLabels[currentRun.status] }}
                </span>
              }
            </div>
            <p class="mt-1 text-sm text-slate-600">
              {{ frequencyLabels[currentRun.frequency] }} &bull; Periodo:
              <span class="font-mono font-medium text-slate-800">
                {{ currentRun.periodStart }} a {{ currentRun.periodEnd }}
              </span>
              &bull; Último cálculo: {{ currentRun.lastCalculatedAt | date: 'dd/MM/yyyy HH:mm' }}
              @if (currentRun.finalizedAt) {
                &bull; Cerrada: {{ currentRun.finalizedAt | date: 'dd/MM/yyyy HH:mm' }}
              }
            </p>
          }
        </div>

        @if (run(); as currentRun) {
          @if (currentRun.status === 'DRAFT') {
            <div class="flex flex-wrap items-center gap-2.5">
              <a
                routerLink="/payroll/advances"
                class="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-semibold text-slate-700 shadow-2xs transition-colors hover:bg-slate-50"
              >
                Adelantos
              </a>
              <button
                type="button"
                [disabled]="busy()"
                (click)="recalculate()"
                class="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-semibold text-slate-800 shadow-2xs transition-colors hover:bg-slate-50 disabled:opacity-50"
              >
                @if (recalculating()) {
                  Recalculando...
                } @else {
                  Recalcular Planilla
                }
              </button>

              <button
                type="button"
                [disabled]="busy() || currentRun.employeeCount === 0"
                (click)="openFinalizeModal()"
                class="inline-flex items-center gap-2 rounded-lg bg-amber-500 px-4 py-2 text-sm font-semibold text-slate-950 shadow-xs transition-colors hover:bg-amber-400 disabled:opacity-50"
              >
                Finalizar Planilla
              </button>
            </div>
          }
        }
      </div>

      <!-- Feedback Alerts -->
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

      @if (loading()) {
        <div class="rounded-xl border border-slate-200 bg-white p-12 text-center text-sm text-slate-500">
          Cargando detalle de planilla...
        </div>
      } @else if (run(); as currentRun) {
        <!-- Summary KPI Cards -->
        <section aria-label="Resumen financiero de planilla" class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <div class="rounded-xl border border-slate-200 bg-white p-4 shadow-2xs">
            <p class="text-xs font-semibold uppercase tracking-wide text-slate-500">Total Devengado</p>
            <p class="mt-2 text-2xl font-bold text-slate-900">
              {{ currentRun.totalGross | currency: 'USD' : 'symbol' : '1.2-2' }}
            </p>
            <p class="mt-1 text-xs text-slate-500">{{ currentRun.employeeCount }} boletas calculadas</p>
          </div>

          <div class="rounded-xl border border-slate-200 bg-white p-4 shadow-2xs">
            <p class="text-xs font-semibold uppercase tracking-wide text-slate-500">Total Deducciones</p>
            <p class="mt-2 text-2xl font-bold text-rose-700">
              {{ currentRun.totalDeductions | currency: 'USD' : 'symbol' : '1.2-2' }}
            </p>
            <p class="mt-1 text-xs text-slate-500">Asistencia, ISSS, AFP e ISR</p>
          </div>

          <div class="rounded-xl border border-amber-300 bg-amber-50/40 p-4 shadow-2xs">
            <p class="text-xs font-semibold uppercase tracking-wide text-amber-900">Líquido a Pagar</p>
            <p class="mt-2 text-2xl font-bold text-slate-950">
              {{ currentRun.totalNet | currency: 'USD' : 'symbol' : '1.2-2' }}
            </p>
            <p class="mt-1 text-xs text-slate-600">Neto consolidado de boletas</p>
          </div>

          <div class="rounded-xl border border-slate-200 bg-white p-4 shadow-2xs">
            <p class="text-xs font-semibold uppercase tracking-wide text-slate-500">Aportes Patronales</p>
            <p class="mt-2 text-2xl font-bold text-slate-800">
              {{ currentRun.totalEmployerContributions | currency: 'USD' : 'symbol' : '1.2-2' }}
            </p>
            <p class="mt-1 text-xs text-slate-500">ISSS (7.50%) + AFP (8.75%) informativo</p>
          </div>
        </section>

        @if (currentRun.status === 'FINALIZED') {
          <div class="rounded-xl border border-emerald-200 bg-emerald-50/60 p-4 text-xs text-emerald-900">
            <strong>Planilla cerrada e inmutable:</strong> los montos y boletas están congelados en
            base de datos. Los cambios salariales y novedades de asistencia comprendidos entre
            <span class="font-mono">{{ currentRun.periodStart }}</span> y
            <span class="font-mono">{{ currentRun.periodEnd }}</span> se encuentran bloqueados.
          </div>
        }

        <!-- Employees Table -->
        <section class="rounded-xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
          <div class="border-b border-slate-200 px-4 py-3.5">
            <h2 class="text-base font-semibold text-slate-900">Boletas por Empleado</h2>
          </div>

          @if (currentRun.items.length === 0) {
            <div class="p-10 text-center text-sm text-slate-500">
              No se encontraron empleados con cobertura laboral en este rango de fechas.
            </div>
          } @else {
            <div tabindex="0" role="region" aria-labelledby="payroll-items-caption" class="table-wrapper">
              <table
                style="--label-2: 'Contrato / Días'; --label-3: 'Devengado'; --label-4: 'Deducciones'; --label-5: 'Líquido'; --label-6: 'Desglose';"
              >
                <caption id="payroll-items-caption" class="visually-hidden">
                  Detalle de boletas por empleado en la planilla
                </caption>
                <thead>
                  <tr>
                    <th scope="col">Empleado</th>
                    <th scope="col">Contrato / Días</th>
                    <th scope="col" class="text-right">Devengado</th>
                    <th scope="col" class="text-right">Deducciones</th>
                    <th scope="col" class="text-right">Líquido</th>
                    <th scope="col" class="text-right">Desglose</th>
                  </tr>
                </thead>
                <tbody>
                  @for (item of currentRun.items; track item.id) {
                    <tr>
                      <th scope="row">
                        <div class="font-semibold text-slate-900">{{ item.employeeFullName }}</div>
                        <div class="text-xs text-slate-500">
                          {{ item.jobTitle }}
                          @if (item.employeeDui) {
                            &bull; DUI: {{ item.employeeDui }}
                          }
                        </div>
                      </th>
                      <td>
                        <div class="text-xs font-medium text-slate-800">
                          {{ contractLabels[item.contractType] ?? item.contractType }}
                        </div>
                        <div class="text-xs text-slate-500">
                          {{ item.coveredDays }} días &bull; Base:
                          {{ item.referenceBaseSalary | currency: 'USD' : 'symbol' : '1.2-2' }}
                        </div>
                      </td>
                      <td class="text-right font-medium text-slate-800">
                        {{ item.grossEarnings | currency: 'USD' : 'symbol' : '1.2-2' }}
                      </td>
                      <td class="text-right text-rose-700">
                        <div>{{ item.totalDeductions | currency: 'USD' : 'symbol' : '1.2-2' }}</div>
                        <div class="text-[11px] text-slate-500">
                          ISSS {{ item.isssEmployee | currency: 'USD' : 'symbol' : '1.2-2' }} &bull;
                          AFP {{ item.afpEmployee | currency: 'USD' : 'symbol' : '1.2-2' }} &bull;
                          ISR {{ item.isrWithholding | currency: 'USD' : 'symbol' : '1.2-2' }}
                        </div>
                      </td>
                      <td class="text-right font-bold text-slate-900 whitespace-nowrap">
                        {{ item.netPay | currency: 'USD' : 'symbol' : '1.2-2' }}
                      </td>
                      <td class="text-right whitespace-nowrap">
                        <button
                          type="button"
                          (click)="openItemDetail(item)"
                          class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-800 transition-colors hover:bg-slate-50"
                        >
                          Ver boleta
                        </button>
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </section>
      }
    </div>

    <!-- Payslip Line-Item Breakdown Modal -->
    @if (selectedItemModalOpen()) {
      <div
        class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-[1px]"
        role="dialog"
        aria-modal="true"
        aria-labelledby="item-detail-modal-title"
      >
        <div class="flex max-h-[90vh] w-full max-w-3xl flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xl">
          <div class="flex items-start justify-between gap-4 border-b border-slate-200 bg-slate-900 px-6 py-4 text-white">
            <div>
              <h2 id="item-detail-modal-title" class="text-lg font-bold">
                Desglose de Boleta
                @if (selectedItemDetail(); as detail) {
                  — {{ detail.employeeFullName }}
                }
              </h2>
              @if (selectedItemDetail(); as detail) {
                <p class="mt-0.5 text-xs text-slate-300">
                  {{ detail.jobTitle }} &bull;
                  {{ contractLabels[detail.contractType] ?? detail.contractType }} &bull;
                  {{ detail.coveredDays }} días cubiertos
                </p>
              }
            </div>
            <button
              type="button"
              (click)="closeItemModal()"
              class="rounded-lg px-2.5 py-1 text-sm font-semibold text-slate-300 hover:bg-slate-800 hover:text-white"
              aria-label="Cerrar desglose"
            >
              &times;
            </button>
          </div>

          <div class="flex-1 overflow-y-auto p-6 space-y-5">
            @if (loadingItemDetail()) {
              <p class="py-10 text-center text-sm text-slate-500">Cargando líneas de la boleta...</p>
            } @else if (selectedItemDetail(); as detail) {
              <!-- Snapshot Metadata -->
              <div class="grid grid-cols-2 gap-3 rounded-xl border border-slate-200 bg-slate-50 p-3.5 text-xs sm:grid-cols-4">
                <div>
                  <span class="block text-slate-500">DUI</span>
                  <span class="font-mono font-semibold text-slate-800">{{ detail.employeeDui || '—' }}</span>
                </div>
                <div>
                  <span class="block text-slate-500">ISSS</span>
                  <span class="font-mono font-semibold text-slate-800">{{ detail.employeeIsss || '—' }}</span>
                </div>
                <div>
                  <span class="block text-slate-500">NUP</span>
                  <span class="font-mono font-semibold text-slate-800">{{ detail.employeeNup || '—' }}</span>
                </div>
                <div>
                  <span class="block text-slate-500">Institución Pensión</span>
                  <span class="font-semibold text-slate-800">
                    {{ (detail.pensionFundInstitution && pensionLabels[detail.pensionFundInstitution]) || detail.pensionFundInstitution || '—' }}
                  </span>
                </div>
              </div>

              <!-- Grouped Line Items -->
              @for (group of groupedLineItems(); track group.type) {
                <div class="rounded-xl border border-slate-200 overflow-hidden">
                  <div class="bg-slate-100 px-4 py-2 text-xs font-bold uppercase tracking-wide text-slate-700">
                    {{ lineTypeLabels[group.type] }}
                  </div>
                  <ul class="divide-y divide-slate-200">
                    @for (line of group.lines; track line.id) {
                      <li class="flex items-center justify-between gap-4 px-4 py-2.5 text-sm">
                        <div class="min-w-0">
                          <p class="font-medium text-slate-900">{{ line.description }}</p>
                          <p class="text-xs text-slate-500">
                            {{ line.conceptCode }} &bull; Cant: {{ line.quantity }} {{ unitLabels[line.unit] }}
                          </p>
                        </div>
                        <span
                          class="shrink-0 font-mono font-semibold"
                          [class.text-emerald-700]="line.lineType === 'EARNING'"
                          [class.text-rose-700]="line.lineType === 'DEDUCTION'"
                          [class.text-slate-700]="line.lineType === 'EMPLOYER_CONTRIBUTION' || line.lineType === 'INFO'"
                        >
                          @if (line.lineType === 'DEDUCTION') {
                            -{{ line.amount | currency: 'USD' : 'symbol' : '1.2-2' }}
                          } @else {
                            {{ line.amount | currency: 'USD' : 'symbol' : '1.2-2' }}
                          }
                        </span>
                      </li>
                    }
                  </ul>
                </div>
              }

              <!-- Totals Footer -->
              <div class="grid grid-cols-1 gap-3 rounded-xl border border-slate-900 bg-slate-900 p-4 text-white sm:grid-cols-3">
                <div>
                  <span class="block text-xs text-slate-400">Total Devengado</span>
                  <span class="text-base font-bold">
                    {{ detail.grossEarnings | currency: 'USD' : 'symbol' : '1.2-2' }}
                  </span>
                </div>
                <div>
                  <span class="block text-xs text-slate-400">Total Deducciones</span>
                  <span class="text-base font-bold text-rose-300">
                    -{{ detail.totalDeductions | currency: 'USD' : 'symbol' : '1.2-2' }}
                  </span>
                </div>
                <div>
                  <span class="block text-xs text-amber-300">Líquido a Recibir</span>
                  <span class="text-lg font-extrabold text-amber-400">
                    {{ detail.netPay | currency: 'USD' : 'symbol' : '1.2-2' }}
                  </span>
                </div>
              </div>
            }
          </div>

          <div class="flex justify-end border-t border-slate-200 bg-slate-50 px-6 py-3">
            <button
              type="button"
              (click)="closeItemModal()"
              class="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-800"
            >
              Cerrar
            </button>
          </div>
        </div>
      </div>
    }

    <!-- High-Risk Finalize Confirmation Modal -->
    @if (finalizeModalOpen()) {
      <div
        class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-[1px]"
        role="dialog"
        aria-modal="true"
        aria-labelledby="finalize-modal-title"
      >
        <div class="w-full max-w-lg rounded-2xl border border-rose-200 bg-white p-6 shadow-xl space-y-4">
          <div class="flex items-start gap-3">
            <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-rose-100 text-rose-700 font-bold">
              !
            </div>
            <div>
              <h2 id="finalize-modal-title" class="text-lg font-bold text-slate-900">
                Confirmar Cierre Definitivo de Planilla
              </h2>
              <p class="mt-1 text-sm text-slate-600">
                Esta acción es <strong>irreversible</strong>. Al finalizar la planilla:
              </p>
            </div>
          </div>

          <ul class="list-disc space-y-1.5 pl-6 text-sm text-slate-700">
            <li>Los montos, retenciones y líneas de todas las boletas quedarán congelados permanentemente.</li>
            <li>No podrás volver a recalcular ni modificar esta planilla.</li>
            <li>
              Se bloqueará el registro o modificación de <strong>cambios salariales</strong> y
              <strong>novedades de asistencia</strong> dentro del periodo liquidado.
            </li>
          </ul>

          <div class="flex items-center justify-end gap-3 border-t border-slate-200 pt-4">
            <button
              type="button"
              [disabled]="finalizing()"
              (click)="closeFinalizeModal()"
              class="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              Cancelar
            </button>
            <button
              type="button"
              [disabled]="finalizing()"
              (click)="confirmFinalize()"
              class="rounded-lg bg-rose-600 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-500 disabled:opacity-50"
            >
              @if (finalizing()) {
                Finalizando planilla...
              } @else {
                Sí, finalizar definitivamente
              }
            </button>
          </div>
        </div>
      </div>
    }
  `,
})
export class PayrollDetailComponent implements OnInit {
  private readonly payrollService = inject(PayrollService);

  readonly id = input.required<string>();

  readonly statusLabels = PAYROLL_STATUS_LABELS;
  readonly frequencyLabels = PAYROLL_FREQUENCY_LABELS;
  readonly lineTypeLabels = PAYROLL_LINE_TYPE_LABELS;
  readonly unitLabels = PAYROLL_UNIT_LABELS;
  readonly contractLabels = PAYROLL_CONTRACT_LABELS;
  readonly pensionLabels = PENSION_INSTITUTION_LABELS;

  readonly loading = signal(true);
  readonly recalculating = signal(false);
  readonly finalizing = signal(false);
  readonly busy = computed(() => this.recalculating() || this.finalizing());

  readonly errorMessage = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);
  readonly run = signal<PayrollRunDetail | null>(null);

  readonly selectedItemModalOpen = signal(false);
  readonly loadingItemDetail = signal(false);
  readonly selectedItemDetail = signal<PayrollItemDetail | null>(null);

  readonly finalizeModalOpen = signal(false);

  readonly groupedLineItems = computed(() => {
    const detail = this.selectedItemDetail();
    if (!detail) {
      return [];
    }
    const order: PayrollLineType[] = ['EARNING', 'DEDUCTION', 'EMPLOYER_CONTRIBUTION', 'INFO'];
    return order
      .map((type) => ({
        type,
        lines: detail.lineItems.filter((line: PayrollLineItem) => line.lineType === type),
      }))
      .filter((group) => group.lines.length > 0);
  });

  ngOnInit(): void {
    this.loadDetail();
  }

  recalculate(): void {
    const currentRun = this.run();
    if (!currentRun || currentRun.status !== 'DRAFT') {
      return;
    }

    this.recalculating.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.payrollService.recalculate(currentRun.id).subscribe({
      next: (updated) => {
        this.run.set(updated);
        this.recalculating.set(false);
        this.successMessage.set('Planilla recalculada exitosamente con los datos más recientes.');
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message ?? 'No fue posible recalcular la planilla.');
        this.recalculating.set(false);
      },
    });
  }

  openFinalizeModal(): void {
    this.finalizeModalOpen.set(true);
  }

  closeFinalizeModal(): void {
    this.finalizeModalOpen.set(false);
  }

  confirmFinalize(): void {
    const currentRun = this.run();
    if (!currentRun || currentRun.status !== 'DRAFT') {
      return;
    }

    this.finalizing.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.payrollService.finalizeRun(currentRun.id).subscribe({
      next: (finalized) => {
        this.run.set(finalized);
        this.finalizing.set(false);
        this.finalizeModalOpen.set(false);
        this.successMessage.set(
          'Planilla finalizada definitivamente. Los montos y bloqueos del periodo ya están activos.'
        );
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message ?? 'No fue posible finalizar la planilla.');
        this.finalizing.set(false);
        this.finalizeModalOpen.set(false);
      },
    });
  }

  openItemDetail(item: PayrollItemSummary): void {
    const currentRun = this.run();
    if (!currentRun) {
      return;
    }

    this.selectedItemModalOpen.set(true);
    this.loadingItemDetail.set(true);
    this.selectedItemDetail.set(null);

    this.payrollService.getItemDetail(currentRun.id, item.id).subscribe({
      next: (detail) => {
        this.selectedItemDetail.set(detail);
        this.loadingItemDetail.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message ?? 'No fue posible cargar el desglose de la boleta.');
        this.loadingItemDetail.set(false);
        this.selectedItemModalOpen.set(false);
      },
    });
  }

  closeItemModal(): void {
    this.selectedItemModalOpen.set(false);
    this.selectedItemDetail.set(null);
  }

  private loadDetail(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.payrollService.getDetail(this.id()).subscribe({
      next: (detail) => {
        this.run.set(detail);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message ?? 'No fue posible cargar la planilla solicitada.');
        this.loading.set(false);
      },
    });
  }
}
