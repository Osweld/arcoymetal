import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of, switchMap } from 'rxjs';
import { UserService } from '../../services/user.service';
import { EmployeeService } from '../../../employee/services/employee.service';
import {
  PageResult,
  ROLE_LABELS,
  USER_STATUS_LABELS,
  UserStatus,
  UserSummary,
} from '../../models/user.model';
import { EmployeeDetails } from '../../../employee/models/employee.model';
import { extractApiErrorMessage } from '../../../../shared/models/api-error.model';

@Component({
  selector: 'app-user-list',
  imports: [RouterLink, FormsModule, DatePipe],
  template: `
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 class="text-xl sm:text-2xl font-bold text-slate-900">
            Cuentas de Usuario y Accesos
          </h2>
          <p class="text-sm text-slate-500">
            Administra las cuentas del personal con acceso al sistema y sus permisos
          </p>
        </div>

        <div class="flex items-center gap-2.5">
          <button
            type="button"
            (click)="loadPage(currentPage())"
            class="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer"
          >
            Actualizar
          </button>

          <a
            routerLink="/users/new"
            class="inline-flex items-center gap-2 rounded-xl bg-amber-500 px-4 py-2.5 text-sm font-bold text-slate-950 shadow-2xs hover:bg-amber-400 transition-colors"
          >
            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" />
            </svg>
            <span>Crear Cuenta de Usuario</span>
          </a>
        </div>
      </div>

      <!-- Filter Bar -->
      <form
        (ngSubmit)="applyFilters()"
        method="GET"
        action="/users"
        class="rounded-xl border border-slate-200 bg-white p-4 shadow-2xs"
      >
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-12">
          <div class="sm:col-span-6">
            <label for="user-search" class="block text-xs font-semibold text-slate-700 mb-1">
              Buscar por correo de acceso
            </label>
            <input
              id="user-search"
              name="search"
              type="search"
              [ngModel]="searchTerm()"
              (ngModelChange)="searchTerm.set($event)"
              autocorrect="off"
              autocapitalize="off"
              spellcheck="false"
              enterkeyhint="search"
              placeholder="Ej. admin@arcoymetal.com.sv..."
              class="block w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-base sm:text-sm text-slate-900 placeholder-slate-400 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
            />
          </div>

          <div class="sm:col-span-3">
            <label for="user-status-filter" class="block text-xs font-semibold text-slate-700 mb-1">
              Estado de cuenta
            </label>
            <select
              id="user-status-filter"
              name="status"
              [ngModel]="statusFilter()"
              (ngModelChange)="onStatusFilterChange($event)"
              class="block w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-base sm:text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
            >
              <option value="">Todos los estados</option>
              <option value="ACTIVE">Activa</option>
              <option value="DISABLED">Desactivada</option>
              <option value="LOCKED">Bloqueada</option>
            </select>
          </div>

          <div class="sm:col-span-3 flex items-end gap-2">
            <button
              type="submit"
              class="flex-1 rounded-lg bg-slate-900 px-3.5 py-2.5 text-xs font-bold text-white hover:bg-slate-800 cursor-pointer"
            >
              Buscar
            </button>
            @if (searchTerm() || statusFilter()) {
              <button
                type="button"
                (click)="clearFilters()"
                class="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer"
              >
                Limpiar
              </button>
            }
          </div>
        </div>
      </form>

      @if (errorMessage()) {
        <div
          role="alert"
          class="rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800 flex items-center justify-between"
        >
          <span>{{ errorMessage() }}</span>
          <button
            type="button"
            (click)="loadPage(currentPage())"
            class="rounded-lg bg-rose-100 px-3 py-1.5 text-xs font-semibold text-rose-900 hover:bg-rose-200 cursor-pointer"
          >
            Reintentar
          </button>
        </div>
      }

      <!-- Table Card -->
      <div class="rounded-xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        @if (loading()) {
          <div class="p-12 text-center text-sm text-slate-500">
            Cargando página de usuarios...
          </div>
        } @else if (pageResult().content.length === 0) {
          <div class="p-12 text-center">
            <p class="text-base font-semibold text-slate-800">No hay cuentas de usuario registradas</p>
            <p class="mt-1 text-xs text-slate-500">
              Crea una cuenta vinculándola a un empleado registrado en el directorio de personal.
            </p>
            <a
              routerLink="/users/new"
              class="mt-4 inline-flex items-center gap-1.5 rounded-lg bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800"
            >
              + Crear Primera Cuenta
            </a>
          </div>
        } @else {
          <div
            tabindex="0"
            role="region"
            aria-labelledby="users-table-caption"
            class="table-wrapper"
          >
            <table
              style="
                --label-2: 'Empleado Vinculado';
                --label-3: 'Roles Asignados';
                --label-4: 'Estado';
                --label-5: 'Fecha de Creación';
                --label-6: 'Acciones';
              "
            >
              <caption id="users-table-caption" class="visually-hidden">
                Listado de cuentas de usuario y permisos asignados
              </caption>
              <thead class="bg-slate-100 text-left text-xs font-bold uppercase tracking-wider text-slate-600">
                <tr>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200">Correo de Acceso</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200">Empleado Vinculado</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200">Roles Asignados</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200">Estado</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200">Fecha de Creación</th>
                  <th scope="col" class="px-5 py-3.5 border-b border-slate-200 text-right">Acciones</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-slate-200 text-sm">
                @for (user of pageResult().content; track user.id) {
                  <tr class="hover:bg-slate-50/80 transition-colors">
                    <th scope="row" class="px-5 py-4 text-left font-normal">
                      <div class="font-bold text-slate-900">{{ user.email }}</div>
                    </th>
                    <td class="px-5 py-4">
                      @if (employeeMap().get(user.employeeId); as emp) {
                        <a
                          [routerLink]="['/employees', emp.employeeId]"
                          class="font-semibold text-amber-700 hover:text-amber-800 hover:underline"
                        >
                          {{ emp.firstName }} {{ emp.lastName }}
                        </a>
                        <div class="text-xs text-slate-500">DUI: {{ emp.dui }}</div>
                      } @else {
                        <a
                          [routerLink]="['/employees', user.employeeId]"
                          class="font-mono text-xs text-slate-600 hover:text-amber-700"
                        >
                          {{ user.employeeId }}
                        </a>
                      }
                    </td>
                    <td class="px-5 py-4">
                      <div class="flex flex-wrap gap-1.5">
                        @for (role of user.roles; track role) {
                          <span
                            class="inline-flex items-center rounded-md bg-amber-100 px-2.5 py-0.5 text-xs font-bold text-amber-900 border border-amber-300/60"
                          >
                            {{ roleLabels[role] }}
                          </span>
                        }
                      </div>
                    </td>
                    <td class="px-5 py-4">
                      <span
                        class="inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold"
                        [class.bg-emerald-100]="user.status === 'ACTIVE'"
                        [class.text-emerald-800]="user.status === 'ACTIVE'"
                        [class.bg-slate-100]="user.status === 'DISABLED'"
                        [class.text-slate-700]="user.status === 'DISABLED'"
                        [class.bg-rose-100]="user.status === 'LOCKED'"
                        [class.text-rose-800]="user.status === 'LOCKED'"
                      >
                        {{ statusLabels[user.status] }}
                      </span>
                    </td>
                    <td class="px-5 py-4 text-slate-600 text-xs">
                      {{ user.createdAt | date: 'mediumDate' }}
                    </td>
                    <td class="px-5 py-4 text-right">
                      <a
                        [routerLink]="['/users', user.id]"
                        class="inline-flex items-center rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-100 hover:text-slate-900"
                      >
                        Gestionar
                      </a>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>

          <!-- Pagination Bar -->
          <div class="flex flex-col gap-3 border-t border-slate-200 bg-slate-50 px-5 py-3.5 sm:flex-row sm:items-center sm:justify-between">
            <div class="text-xs text-slate-600">
              Página <span class="font-bold text-slate-900">{{ pageResult().page + 1 }}</span> de
              <span class="font-bold text-slate-900">{{ pageResult().totalPages || 1 }}</span>
              &bull; Total: <span class="font-bold text-slate-900">{{ pageResult().totalElements }}</span> cuentas
            </div>

            <div class="flex items-center gap-2">
              <button
                type="button"
                [disabled]="pageResult().first"
                (click)="loadPage(currentPage() - 1)"
                class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-100 disabled:opacity-40 cursor-pointer"
              >
                &larr; Anterior
              </button>
              <button
                type="button"
                [disabled]="pageResult().last"
                (click)="loadPage(currentPage() + 1)"
                class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-100 disabled:opacity-40 cursor-pointer"
              >
                Siguiente &rarr;
              </button>
            </div>
          </div>
        }
      </div>
    </div>
  `,
})
export class UserListComponent implements OnInit {
  private readonly userService = inject(UserService);
  private readonly employeeService = inject(EmployeeService);

  readonly currentPage = signal(0);
  readonly pageSize = signal(10);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly searchTerm = signal('');
  readonly statusFilter = signal<UserStatus | ''>('');

  readonly employeeCache = signal<Record<string, EmployeeDetails>>({});
  readonly pageResult = signal<PageResult<UserSummary>>({
    content: [],
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0,
    first: true,
    last: true,
  });

  readonly roleLabels = ROLE_LABELS;
  readonly statusLabels = USER_STATUS_LABELS;

  readonly employeeMap = computed(() => {
    const map = new Map<string, EmployeeDetails>();
    for (const [id, emp] of Object.entries(this.employeeCache())) {
      map.set(id, emp);
    }
    return map;
  });

  ngOnInit(): void {
    this.loadPage(0);
  }

  applyFilters(): void {
    this.loadPage(0);
  }

  onStatusFilterChange(status: UserStatus | ''): void {
    this.statusFilter.set(status);
    this.loadPage(0);
  }

  clearFilters(): void {
    this.searchTerm.set('');
    this.statusFilter.set('');
    this.loadPage(0);
  }

  loadPage(page: number): void {
    if (page < 0) return;
    this.loading.set(true);
    this.errorMessage.set(null);

    this.userService
      .getUsers(page, this.pageSize(), {
        search: this.searchTerm(),
        status: this.statusFilter(),
      })
      .pipe(
        switchMap((users) => {
          const cache = this.employeeCache();
          const missingIds = Array.from(
            new Set(users.content.map((u) => u.employeeId).filter((id) => !cache[id]))
          );
          if (missingIds.length === 0) {
            return of({ users, resolved: [] as EmployeeDetails[] });
          }
          return forkJoin(
            missingIds.map((id) =>
              this.employeeService.getEmployeeById(id).pipe(catchError(() => of(null)))
            )
          ).pipe(
            switchMap((results) =>
              of({
                users,
                resolved: results.filter((emp): emp is EmployeeDetails => emp !== null),
              })
            )
          );
        })
      )
      .subscribe({
        next: ({ users, resolved }) => {
          this.currentPage.set(users.page);
          this.pageResult.set(users);
          if (resolved.length > 0) {
            this.employeeCache.update((prev) => {
              const next = { ...prev };
              for (const emp of resolved) {
                next[emp.employeeId] = emp;
              }
              return next;
            });
          }
          this.loading.set(false);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(
              err,
              'No se pudieron cargar las cuentas de usuario. Intenta nuevamente.'
            )
          );
          this.loading.set(false);
        },
      });
  }
}
