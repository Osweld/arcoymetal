export type PayrollStatus = 'DRAFT' | 'FINALIZED';

export type PayrollFrequency = 'BIWEEKLY' | 'MONTHLY';

export type PayrollLineType = 'EARNING' | 'DEDUCTION' | 'EMPLOYER_CONTRIBUTION' | 'INFO';

export type PayrollUnit = 'DAYS' | 'HOURS' | 'MINUTES' | 'PERCENT' | 'FIXED';

export interface CreatePayrollRunRequest {
  periodStart: string;
  periodEnd: string;
  frequency: PayrollFrequency;
  description: string;
}

export interface PayrollRunSummary {
  id: string;
  periodStart: string;
  periodEnd: string;
  frequency: PayrollFrequency;
  description: string;
  status: PayrollStatus;
  employeeCount: number;
  totalGross: number;
  totalDeductions: number;
  totalNet: number;
  totalEmployerContributions: number;
  lastCalculatedAt: string;
  finalizedAt: string | null;
  finalizedBy: string | null;
}

export interface PayrollItemSummary {
  id: string;
  employeeId: string;
  employeeFullName: string;
  employeeDui: string | null;
  contractType: string;
  jobTitle: string;
  referenceBaseSalary: number;
  coveredDays: number;
  grossEarnings: number;
  attendanceDeductions: number;
  isssEmployee: number;
  afpEmployee: number;
  isrWithholding: number;
  totalDeductions: number;
  netPay: number;
  employerContributions: number;
}

export interface PayrollRunDetail extends PayrollRunSummary {
  items: PayrollItemSummary[];
}

export interface PayrollLineItem {
  id: string;
  lineOrder: number;
  lineType: PayrollLineType;
  conceptCode: string;
  description: string;
  quantity: number;
  unit: PayrollUnit;
  amount: number;
}

export interface PayrollItemDetail {
  id: string;
  payrollRunId: string;
  employeeId: string;
  employeeFullName: string;
  employeeDui: string | null;
  employeeNit: string | null;
  employeeIsss: string | null;
  employeeNup: string | null;
  pensionFundInstitution: string | null;
  contractType: string;
  jobTitle: string;
  referenceBaseSalary: number;
  coveredDays: number;
  grossEarnings: number;
  attendanceDeductions: number;
  isssEmployee: number;
  afpEmployee: number;
  isrWithholding: number;
  totalDeductions: number;
  netPay: number;
  employerContributions: number;
  lineItems: PayrollLineItem[];
}

export interface PagedPayrollRunsResponse {
  content: PayrollRunSummary[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface PayrollListFilters {
  status?: PayrollStatus | '';
  frequency?: PayrollFrequency | '';
  year?: number | null;
}

export const PAYROLL_STATUS_LABELS: Record<PayrollStatus, string> = {
  DRAFT: 'Borrador',
  FINALIZED: 'Finalizada',
};

export const PAYROLL_FREQUENCY_LABELS: Record<PayrollFrequency, string> = {
  BIWEEKLY: 'Quincenal',
  MONTHLY: 'Mensual',
};

export const PAYROLL_LINE_TYPE_LABELS: Record<PayrollLineType, string> = {
  EARNING: 'Ingresos y Recargos',
  DEDUCTION: 'Deducciones y Retenciones',
  EMPLOYER_CONTRIBUTION: 'Aportes Patronales (Informativo)',
  INFO: 'Registros Informativos',
};

export const PAYROLL_UNIT_LABELS: Record<PayrollUnit, string> = {
  DAYS: 'días',
  HOURS: 'h',
  MINUTES: 'min',
  PERCENT: '%',
  FIXED: 'fijo',
};

export const PAYROLL_CONTRACT_LABELS: Record<string, string> = {
  FULL_TIME: 'Tiempo Completo',
  PART_TIME: 'Medio Tiempo',
  TEMPORARY: 'Temporal',
  CONTRACTOR: 'Servicios Profesionales',
  INTERN: 'Pasantía',
};

export const PENSION_INSTITUTION_LABELS: Record<string, string> = {
  AFP_CONFIA: 'AFP Confía',
  AFP_CRECER: 'AFP Crecer',
  ISP: 'ISP',
};

export type SalaryAdvanceStatus = 'PENDING' | 'APPLIED' | 'CANCELLED';

export interface CreateSalaryAdvanceRequest {
  employeeId: string;
  advanceDate: string;
  amount: number;
  notes?: string | null;
}

export interface SalaryAdvance {
  id: string;
  employeeId: string;
  employeeFullName: string;
  employeeDui: string | null;
  advanceDate: string;
  amount: number;
  notes: string | null;
  status: SalaryAdvanceStatus;
  appliedPayrollRunId: string | null;
  appliedAmount: number | null;
  appliedAt: string | null;
  cancelledAt: string | null;
  cancelledBy: string | null;
  cancellationReason: string | null;
}

export interface PagedSalaryAdvancesResponse {
  content: SalaryAdvance[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface SalaryAdvanceFilters {
  employeeId?: string;
  status?: SalaryAdvanceStatus | '';
}

export const SALARY_ADVANCE_STATUS_LABELS: Record<SalaryAdvanceStatus, string> = {
  PENDING: 'Pendiente',
  APPLIED: 'Descontado',
  CANCELLED: 'Anulado',
};
