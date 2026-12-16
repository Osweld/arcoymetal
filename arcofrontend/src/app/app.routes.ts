import { Routes } from '@angular/router';
import { MainLayoutComponent } from './core/layout/main-layout/main-layout.component';
import {
  authGuard,
  guestGuard,
  passwordChangeRequiredGuard,
  roleGuard,
} from './core/auth/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/pages/login/login.component').then((m) => m.LoginComponent),
    title: 'Iniciar Sesión — Arco & Metal Mecánica',
  },
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        pathMatch: 'full',
        redirectTo: 'dashboard',
      },
      {
        path: 'settings',
        loadComponent: () =>
          import('./features/auth/pages/account-settings/account-settings.component').then(
            (m) => m.AccountSettingsComponent
          ),
        title: 'Configuración de Cuenta — Arco & Metal Mecánica',
      },
      {
        path: 'change-password',
        loadComponent: () =>
          import('./features/auth/pages/account-settings/account-settings.component').then(
            (m) => m.AccountSettingsComponent
          ),
        title: 'Cambiar Contraseña — Arco & Metal Mecánica',
      },
      {
        path: 'dashboard',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import('./features/dashboard/pages/dashboard-page/dashboard-page.component').then(
            (m) => m.DashboardPageComponent
          ),
        title: 'Panel General — Arco & Metal Mecánica',
      },
      {
        path: 'employees',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import('./features/employee/pages/employee-list/employee-list.component').then(
            (m) => m.EmployeeListComponent
          ),
        title: 'Empleados — Arco & Metal Mecánica',
      },
      {
        path: 'employees/new',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/employee/pages/employee-form/employee-form.component').then(
            (m) => m.EmployeeFormComponent
          ),
        title: 'Registrar Empleado — Arco & Metal Mecánica',
      },
      {
        path: 'employees/:id',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import('./features/employee/pages/employee-detail/employee-detail.component').then(
            (m) => m.EmployeeDetailComponent
          ),
        title: 'Expediente de Empleado — Arco & Metal Mecánica',
      },
      {
        path: 'attendance',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import(
            './features/time-attendance/pages/attendance-list/attendance-list.component'
          ).then((m) => m.AttendanceListComponent),
        title: 'Asistencia y Novedades — Arco & Metal Mecánica',
      },
      {
        path: 'attendance/new',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import(
            './features/time-attendance/pages/attendance-form/attendance-form.component'
          ).then((m) => m.AttendanceFormComponent),
        title: 'Registrar Novedad — Arco & Metal Mecánica',
      },
      {
        path: 'attendance/:id/edit',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import(
            './features/time-attendance/pages/attendance-form/attendance-form.component'
          ).then((m) => m.AttendanceFormComponent),
        title: 'Editar Novedad — Arco & Metal Mecánica',
      },
      {
        path: 'attendance/holidays',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import(
            './features/time-attendance/pages/holiday-calendar/holiday-calendar.component'
          ).then((m) => m.HolidayCalendarComponent),
        title: 'Calendario de Asuetos — Arco & Metal Mecánica',
      },
      {
        path: 'users',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/identity-access/pages/user-list/user-list.component').then(
            (m) => m.UserListComponent
          ),
        title: 'Usuarios y Accesos — Arco & Metal Mecánica',
      },
      {
        path: 'users/new',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/identity-access/pages/user-form/user-form.component').then(
            (m) => m.UserFormComponent
          ),
        title: 'Nueva Cuenta de Usuario — Arco & Metal Mecánica',
      },
      {
        path: 'users/:id',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/identity-access/pages/user-detail/user-detail.component').then(
            (m) => m.UserDetailComponent
          ),
        title: 'Gestionar Cuenta de Usuario — Arco & Metal Mecánica',
      },
      {
        path: 'inventory',
        canActivate: [passwordChangeRequiredGuard],
        loadComponent: () =>
          import('./shared/components/coming-soon/coming-soon.component').then(
            (m) => m.ComingSoonComponent
          ),
        data: { module: 'inventory' },
        title: 'Inventario — Arco & Metal Mecánica',
      },
      {
        path: 'payroll',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/payroll/pages/payroll-list/payroll-list.component').then(
            (m) => m.PayrollListComponent
          ),
        title: 'Planillas y Boletas — Arco & Metal Mecánica',
      },
      {
        path: 'payroll/new',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/payroll/pages/payroll-form/payroll-form.component').then(
            (m) => m.PayrollFormComponent
          ),
        title: 'Nueva Planilla — Arco & Metal Mecánica',
      },
      {
        path: 'payroll/advances',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/payroll/pages/salary-advances/salary-advances.component').then(
            (m) => m.SalaryAdvancesComponent
          ),
        title: 'Adelantos Salariales — Arco & Metal Mecánica',
      },
      {
        path: 'payroll/:id',
        canActivate: [passwordChangeRequiredGuard, roleGuard(['ADMINISTRATOR'])],
        loadComponent: () =>
          import('./features/payroll/pages/payroll-detail/payroll-detail.component').then(
            (m) => m.PayrollDetailComponent
          ),
        title: 'Detalle de Planilla — Arco & Metal Mecánica',
      },
    ],
  },
  {
    path: '**',
    redirectTo: 'dashboard',
  },
];
