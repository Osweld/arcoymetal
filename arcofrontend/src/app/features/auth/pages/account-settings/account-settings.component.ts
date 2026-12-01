import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../../core/auth/services/auth.service';
import { ROLE_LABELS, USER_STATUS_LABELS } from '../../../identity-access/models/user.model';
import { extractApiErrorMessage } from '../../../../shared/models/api-error.model';

@Component({
  selector: 'app-account-settings',
  imports: [ReactiveFormsModule],
  template: `
    <div class="mx-auto max-w-3xl space-y-6">
      <div>
        <h2 class="text-xl sm:text-2xl font-bold text-slate-900">
          Configuración de Cuenta
        </h2>
        <p class="text-sm text-slate-500">
          Consulta tu perfil de acceso y actualiza tu contraseña personal de forma segura.
        </p>
      </div>

      @if (authService.mustChangePassword()) {
        <div
          role="alert"
          class="rounded-xl border border-amber-300 bg-amber-50 p-4 text-sm text-amber-900"
        >
          <p class="font-bold">Cambio de contraseña obligatorio</p>
          <p class="mt-1 text-xs text-amber-800">
            Ingresaste con una contraseña temporal. Debes establecer una contraseña personal definitiva para acceder al resto del sistema.
          </p>
        </div>
      }

      @if (authService.currentUser(); as user) {
        <!-- Current Account Summary -->
        <section class="rounded-xl border border-slate-200 bg-white p-6 shadow-2xs">
          <h3 class="text-xs font-bold uppercase tracking-wider text-slate-500 border-b border-slate-100 pb-2 mb-4">
            Cuenta Conectada
          </h3>
          <dl class="grid grid-cols-1 gap-4 sm:grid-cols-3 text-sm">
            <div>
              <dt class="text-xs text-slate-500">Correo electrónico</dt>
              <dd class="mt-0.5 font-semibold text-slate-900 break-all">{{ user.email }}</dd>
            </div>
            <div>
              <dt class="text-xs text-slate-500">Roles asignados</dt>
              <dd class="mt-1 flex flex-wrap gap-1.5">
                @for (role of user.roles; track role) {
                  <span
                    class="inline-flex items-center rounded bg-amber-100 px-2 py-0.5 text-[11px] font-bold text-amber-900"
                  >
                    {{ roleLabels[role] }}
                  </span>
                }
              </dd>
            </div>
            <div>
              <dt class="text-xs text-slate-500">Estado de la cuenta</dt>
              <dd class="mt-1">
                <span class="inline-flex items-center rounded-full bg-emerald-100 px-2.5 py-0.5 text-xs font-semibold text-emerald-800">
                  {{ statusLabels[user.status] }}
                </span>
              </dd>
            </div>
          </dl>
        </section>
      }

      @if (successMessage()) {
        <div
          role="status"
          class="rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm font-medium text-emerald-900"
        >
          {{ successMessage() }}
        </div>
      }

      @if (serverError()) {
        <div
          role="alert"
          aria-live="assertive"
          class="rounded-xl border border-rose-300 bg-rose-50 p-4 text-sm text-rose-900"
        >
          {{ serverError() }}
        </div>
      }

      <!-- Change Password Form -->
      <form
        [formGroup]="passwordForm"
        (ngSubmit)="onSubmit()"
        method="POST"
        novalidate
        class="rounded-xl border border-slate-200 bg-white p-6 shadow-2xs space-y-5"
      >
        <fieldset class="space-y-4">
          <div class="flex items-center justify-between border-b border-slate-100 pb-3">
            <legend class="text-base font-bold text-slate-900">
              Cambiar Contraseña
            </legend>
            <button
              type="button"
              (click)="togglePasswordVisibility()"
              [attr.aria-pressed]="showPasswords()"
              class="text-xs font-semibold text-amber-700 hover:text-amber-800 cursor-pointer"
            >
              {{ showPasswords() ? 'Ocultar contraseñas' : 'Mostrar contraseñas' }}
            </button>
          </div>

          <div>
            <label for="cfg-currentPassword" class="block text-sm font-semibold text-slate-800 mb-1.5">
              Contraseña actual <span class="text-rose-600">*</span>
            </label>
            <input
              id="cfg-currentPassword"
              name="currentPassword"
              [type]="showPasswords() ? 'text' : 'password'"
              formControlName="currentPassword"
              autocomplete="current-password"
              required
              [attr.aria-describedby]="showError('currentPassword') ? 'err-currentPassword' : null"
              class="block w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-base sm:text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
            />
            @if (showError('currentPassword')) {
              <p id="err-currentPassword" role="alert" class="mt-1 text-xs font-medium text-rose-600">
                Ingresa tu contraseña actual.
              </p>
            }
          </div>

          <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label for="cfg-newPassword" class="block text-sm font-semibold text-slate-800 mb-1.5">
                Nueva contraseña <span class="text-rose-600">*</span>
              </label>
              <input
                id="cfg-newPassword"
                name="newPassword"
                [type]="showPasswords() ? 'text' : 'password'"
                formControlName="newPassword"
                autocomplete="new-password"
                minlength="8"
                maxlength="64"
                required
                [attr.aria-describedby]="showError('newPassword') ? 'err-newPassword' : 'help-newPassword'"
                class="block w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-base sm:text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
              />
              <span id="help-newPassword" class="mt-1 block text-[11px] text-slate-500">
                Mínimo 8 caracteres, incluyendo al menos una letra y un número.
              </span>
              @if (showError('newPassword')) {
                <p id="err-newPassword" role="alert" class="mt-1 text-xs font-medium text-rose-600">
                  La nueva contraseña debe tener entre 8 y 64 caracteres, con al menos una letra y un número.
                </p>
              }
            </div>

            <div>
              <label for="cfg-confirmPassword" class="block text-sm font-semibold text-slate-800 mb-1.5">
                Confirmar nueva contraseña <span class="text-rose-600">*</span>
              </label>
              <input
                id="cfg-confirmPassword"
                name="confirmPassword"
                [type]="showPasswords() ? 'text' : 'password'"
                formControlName="confirmPassword"
                autocomplete="new-password"
                required
                [attr.aria-describedby]="showError('confirmPassword') || showMismatchError() ? 'err-confirmPassword' : null"
                class="block w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-base sm:text-sm text-slate-900 focus:border-amber-500 focus:outline-none focus:ring-2 focus:ring-amber-500/20"
              />
              @if (showError('confirmPassword')) {
                <p id="err-confirmPassword" role="alert" class="mt-1 text-xs font-medium text-rose-600">
                  Confirma tu nueva contraseña.
                </p>
              } @else if (showMismatchError()) {
                <p id="err-confirmPassword" role="alert" class="mt-1 text-xs font-medium text-rose-600">
                  Las contraseñas nuevas no coinciden.
                </p>
              }
            </div>
          </div>
        </fieldset>

        <div class="flex items-center justify-between gap-3 border-t border-slate-100 pt-4">
          <p class="text-xs text-slate-500">
            Al guardar, se renovará tu sesión actual y se cerrarán otras sesiones previas.
          </p>
          <button
            type="submit"
            [disabled]="saving()"
            class="rounded-xl bg-amber-500 px-5 py-2.5 text-xs font-bold text-slate-950 shadow-xs hover:bg-amber-400 disabled:opacity-60 cursor-pointer whitespace-nowrap"
          >
            {{ saving() ? 'Actualizando...' : 'Actualizar Contraseña' }}
          </button>
        </div>
      </form>
    </div>
  `,
})
export class AccountSettingsComponent {
  readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);

  readonly showPasswords = signal(false);
  readonly saving = signal(false);
  readonly submitAttempted = signal(false);
  readonly serverError = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);

  readonly roleLabels = ROLE_LABELS;
  readonly statusLabels = USER_STATUS_LABELS;

  readonly passwordForm = this.fb.nonNullable.group(
    {
      currentPassword: ['', [Validators.required]],
      newPassword: [
        '',
        [
          Validators.required,
          Validators.minLength(8),
          Validators.maxLength(64),
          Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d).+$/),
        ],
      ],
      confirmPassword: ['', [Validators.required]],
    },
    { validators: [passwordsMatchValidator] }
  );

  togglePasswordVisibility(): void {
    this.showPasswords.update((v) => !v);
  }

  showError(controlName: 'currentPassword' | 'newPassword' | 'confirmPassword'): boolean {
    const control = this.passwordForm.controls[controlName];
    return control.invalid && (control.touched || this.submitAttempted());
  }

  showMismatchError(): boolean {
    const confirmCtrl = this.passwordForm.controls.confirmPassword;
    return (
      this.passwordForm.hasError('passwordMismatch') &&
      (confirmCtrl.touched || this.submitAttempted())
    );
  }

  onSubmit(): void {
    this.submitAttempted.set(true);
    this.serverError.set(null);
    this.successMessage.set(null);

    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    const wasForcedChange = this.authService.mustChangePassword();
    this.saving.set(true);
    const { currentPassword, newPassword } = this.passwordForm.getRawValue();

    this.authService.changePassword({ currentPassword, newPassword }).subscribe({
      next: () => {
        this.saving.set(false);
        this.submitAttempted.set(false);
        this.passwordForm.reset({
          currentPassword: '',
          newPassword: '',
          confirmPassword: '',
        });
        if (wasForcedChange) {
          this.router.navigate(['/dashboard']);
        } else {
          this.successMessage.set('Tu contraseña se actualizó correctamente.');
        }
      },
      error: (err) => {
        this.saving.set(false);
        this.serverError.set(
          extractApiErrorMessage(err, 'No se pudo actualizar la contraseña. Verifica los datos.')
        );
      },
    });
  }
}

function passwordsMatchValidator(group: AbstractControl): ValidationErrors | null {
  const newPassword = group.get('newPassword')?.value ?? '';
  const confirmPassword = group.get('confirmPassword')?.value ?? '';
  if (confirmPassword && newPassword !== confirmPassword) {
    return { passwordMismatch: true };
  }
  return null;
}
