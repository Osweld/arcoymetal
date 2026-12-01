import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { describe, expect, it, vi } from 'vitest';
import { AccountSettingsComponent } from './account-settings.component';
import { AuthService } from '../../../../core/auth/services/auth.service';

describe('AccountSettingsComponent', () => {
  it('validates password match and navigates to /dashboard after forced password change', () => {
    const changePassword = vi.fn().mockReturnValue(
      of({
        accessToken: 'fresh-jwt',
        expiresInSeconds: 900,
        user: {
          id: 'u-1',
          employeeId: 'e-1',
          email: 'manager@arcoymetal.com.sv',
          roles: ['MANAGER'],
          status: 'ACTIVE',
          mustChangePassword: false,
        },
      })
    );

    TestBed.configureTestingModule({
      imports: [AccountSettingsComponent],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            currentUser: () => ({
              id: 'u-1',
              employeeId: 'e-1',
              email: 'manager@arcoymetal.com.sv',
              roles: ['MANAGER'],
              status: 'ACTIVE',
              mustChangePassword: true,
            }),
            mustChangePassword: () => true,
            changePassword,
          },
        },
      ],
    });

    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(AccountSettingsComponent);
    fixture.detectChanges();

    const component = fixture.componentInstance;

    // Empty confirmPassword renders an inline required error
    component.passwordForm.setValue({
      currentPassword: 'TempPassword1!',
      newPassword: 'NewPassword9!',
      confirmPassword: '',
    });
    component.onSubmit();
    fixture.detectChanges();
    expect(changePassword).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Confirma tu nueva contraseña.');

    // Mismatch prevents submission
    component.passwordForm.setValue({
      currentPassword: 'TempPassword1!',
      newPassword: 'NewPassword9!',
      confirmPassword: 'DifferentPassword9!',
    });
    component.onSubmit();
    expect(changePassword).not.toHaveBeenCalled();

    // Matching valid password submits and navigates to /dashboard
    component.passwordForm.patchValue({ confirmPassword: 'NewPassword9!' });
    component.onSubmit();

    expect(changePassword).toHaveBeenCalledWith({
      currentPassword: 'TempPassword1!',
      newPassword: 'NewPassword9!',
    });
    expect(navigateSpy).toHaveBeenCalledWith(['/dashboard']);
  });
});
