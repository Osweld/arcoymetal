export type IncidentType =
  | 'OVERTIME'
  | 'HOLIDAY_OR_REST_DAY_WORK'
  | 'UNJUSTIFIED_ABSENCE'
  | 'TARDINESS'
  | 'PAID_LEAVE'
  | 'UNPAID_LEAVE'
  | 'MEDICAL_INCAPACITY'
  | 'VACATION';

export type IncidentStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED';

export type IncidentUnit = 'HOURS' | 'DAYS' | 'MINUTES';

export const INCIDENT_TYPE_LABELS: Record<IncidentType, string> = {
  OVERTIME: 'Horas extra',
  HOLIDAY_OR_REST_DAY_WORK: 'Trabajo en asueto o descanso',
  UNJUSTIFIED_ABSENCE: 'Ausencia injustificada',
  TARDINESS: 'Tardanza',
  PAID_LEAVE: 'Permiso con goce de sueldo',
  UNPAID_LEAVE: 'Permiso sin goce de sueldo',
  MEDICAL_INCAPACITY: 'Incapacidad médica (ISSS)',
  VACATION: 'Vacación anual',
};

export const INCIDENT_STATUS_LABELS: Record<IncidentStatus, string> = {
  PENDING: 'Pendiente de aprobación',
  APPROVED: 'Aprobada',
  REJECTED: 'Rechazada',
  CANCELLED: 'Anulada',
};

export const INCIDENT_UNIT_LABELS: Record<IncidentUnit, string> = {
  HOURS: 'Horas',
  DAYS: 'Días',
  MINUTES: 'Minutos',
};

export interface Holiday {
  id: string;
  holidayDate: string;
  name: string;
  description: string | null;
}

export interface HolidayPayload {
  holidayDate: string;
  name: string;
  description?: string | null;
}

export interface AttendanceIncident {
  id: string;
  employeeId: string;
  employeeFullName: string | null;
  employeeDui: string | null;
  incidentDate: string;
  incidentType: IncidentType;
  status: IncidentStatus;
  unit: IncidentUnit;
  quantity: number;
  startTime: string | null;
  endTime: string | null;
  ordinaryDaytimeHours: number;
  ordinaryNighttimeHours: number;
  daytimeOvertimeHours: number;
  nighttimeOvertimeHours: number;
  holiday: boolean;
  weeklyRestDay: boolean;
  referenceDocument: string | null;
  notes: string | null;
  recordedByUserId: string;
  reviewedByUserId: string | null;
  reviewedAt: string | null;
  rejectionReason: string | null;
  cancellationReason: string | null;
}

export interface AttendanceIncidentPage {
  content: AttendanceIncident[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface RecordAttendanceIncidentPayload {
  employeeId: string;
  incidentDate: string;
  incidentType: IncidentType;
  unit?: IncidentUnit | null;
  quantity?: number | null;
  startTime?: string | null;
  endTime?: string | null;
  referenceDocument?: string | null;
  notes?: string | null;
}

export interface RecordAttendanceIncidentRangePayload {
  employeeId: string;
  startDate: string;
  endDate: string;
  incidentType: 'MEDICAL_INCAPACITY' | 'VACATION';
  referenceDocument?: string | null;
  notes?: string | null;
}

export interface UpdateAttendanceIncidentPayload {
  incidentDate: string;
  incidentType: IncidentType;
  unit?: IncidentUnit | null;
  quantity?: number | null;
  startTime?: string | null;
  endTime?: string | null;
  referenceDocument?: string | null;
  notes?: string | null;
}

export interface AttendanceSearchFilters {
  employeeId?: string;
  fromDate?: string;
  toDate?: string;
  type?: IncidentType | '';
  status?: IncidentStatus | '';
}
