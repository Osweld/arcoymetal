import { Component, inject, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/services/auth.service';
import { ROLE_LABELS } from '../../../features/identity-access/models/user.model';

@Component({
  selector: 'app-header',
  imports: [RouterLink],
  template: `
    <header
      class="sticky top-0 z-20 flex h-16 items-center justify-between gap-4 border-b border-slate-200 bg-white/95 px-4 sm:px-6 lg:px-8 backdrop-blur"
    >
      <div class="flex min-w-0 items-center gap-3">
        <button
          type="button"
          (click)="toggleMobileMenu.emit()"
          class="inline-flex shrink-0 items-center justify-center rounded-lg p-2 text-slate-600 hover:bg-slate-100 hover:text-slate-900 lg:hidden"
          aria-label="Abrir menú de navegación"
        >
          <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M4 6h16M4 12h16M4 18h16" />
          </svg>
        </button>

        <a
          routerLink="/dashboard"
          class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-white p-0.5 ring-1 ring-slate-200 shadow-2xs lg:hidden overflow-hidden"
          aria-label="Ir al Panel General"
        >
          <img
            src="images/logo-full.jpg"
            alt="Logo de Arco &amp; Metal Mecánica"
            class="h-full w-full rounded-full object-contain"
          />
        </a>

        <div class="min-w-0">
          <h1 class="truncate text-sm sm:text-base font-bold text-slate-900">
            Sistema de Gestión Administrativa
          </h1>
          <p class="hidden sm:block truncate text-xs text-slate-500">
            Arco &amp; Metal Mecánica &mdash; Metapán, Santa Ana, El Salvador
          </p>
        </div>
      </div>

      <div class="flex shrink-0 items-center gap-3 sm:gap-4 pr-1">
        @if (authService.currentUser(); as user) {
          <div class="flex items-center gap-3">
            <div class="hidden md:flex flex-col items-end text-right">
              <p class="text-xs font-semibold text-slate-800 whitespace-nowrap">{{ user.email }}</p>
              <div class="flex flex-wrap items-center justify-end gap-1.5 mt-0.5">
                @for (role of user.roles; track role) {
                  <span
                    class="inline-flex items-center whitespace-nowrap rounded-md bg-amber-100 px-2 py-0.5 text-[10px] font-bold uppercase tracking-wide text-amber-800"
                  >
                    {{ roleLabels[role] }}
                  </span>
                }
              </div>
            </div>

            <a
              routerLink="/settings"
              class="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100 hover:text-slate-900 transition-colors"
              title="Configuración de cuenta y contraseña"
            >
              <svg class="h-4 w-4 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8">
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"
                />
                <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
              <span class="hidden sm:inline">Configuración</span>
            </a>

            <button
              type="button"
              (click)="authService.logout()"
              class="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100 hover:text-slate-900 transition-colors cursor-pointer"
              title="Cerrar sesión en el sistema"
            >
              <svg class="h-4 w-4 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8">
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15m3 0l3-3m0 0l-3-3m3 3H9"
                />
              </svg>
              <span>Cerrar sesión</span>
            </button>
          </div>
        }
      </div>
    </header>
  `,
})
export class HeaderComponent {
  readonly authService = inject(AuthService);
  readonly toggleMobileMenu = output<void>();
  readonly roleLabels = ROLE_LABELS;
}
