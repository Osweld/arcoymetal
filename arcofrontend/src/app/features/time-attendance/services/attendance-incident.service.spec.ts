import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AttendanceIncidentService } from './attendance-incident.service';

describe('AttendanceIncidentService', () => {
  let service: AttendanceIncidentService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AttendanceIncidentService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should query paginated attendance incidents with filters', () => {
    service
      .search(1, 10, {
        employeeId: 'emp-1',
        fromDate: '2026-05-01',
        toDate: '2026-05-15',
        type: 'OVERTIME',
        status: 'PENDING',
      })
      .subscribe((page) => {
        expect(page.totalElements).toBe(0);
      });

    const req = httpMock.expectOne(
      (r) =>
        r.url === '/api/v1/attendance-incidents' &&
        r.params.get('page') === '1' &&
        r.params.get('size') === '10' &&
        r.params.get('employeeId') === 'emp-1' &&
        r.params.get('type') === 'OVERTIME' &&
        r.params.get('status') === 'PENDING'
    );
    expect(req.request.method).toBe('GET');
    req.flush({
      content: [],
      page: 1,
      size: 10,
      totalElements: 0,
      totalPages: 0,
      hasNext: false,
      hasPrevious: true,
    });
  });

  it('should approve, reject, and cancel incidents via POST endpoints', () => {
    service.approve('inc-1').subscribe();
    const approveReq = httpMock.expectOne('/api/v1/attendance-incidents/inc-1/approve');
    expect(approveReq.request.method).toBe('POST');
    approveReq.flush({});

    service.reject('inc-2', 'No procede').subscribe();
    const rejectReq = httpMock.expectOne('/api/v1/attendance-incidents/inc-2/reject');
    expect(rejectReq.request.method).toBe('POST');
    expect(rejectReq.request.body).toEqual({ rejectionReason: 'No procede' });
    rejectReq.flush({});

    service.cancel('inc-3', 'Duplicado').subscribe();
    const cancelReq = httpMock.expectOne('/api/v1/attendance-incidents/inc-3/cancel');
    expect(cancelReq.request.method).toBe('POST');
    expect(cancelReq.request.body).toEqual({ cancellationReason: 'Duplicado' });
    cancelReq.flush({});
  });

  it('should record multi-day incapacity or vacation via /range endpoint', () => {
    service
      .recordRange({
        employeeId: 'emp-1',
        startDate: '2026-06-14',
        endDate: '2026-06-16',
        incidentType: 'MEDICAL_INCAPACITY',
        referenceDocument: 'ISSS-99',
        notes: 'Reposo',
      })
      .subscribe((items) => {
        expect(items).toHaveLength(3);
      });

    const req = httpMock.expectOne('/api/v1/attendance-incidents/range');
    expect(req.request.method).toBe('POST');
    expect(req.request.body.startDate).toBe('2026-06-14');
    expect(req.request.body.endDate).toBe('2026-06-16');
    req.flush([{}, {}, {}]);
  });
});
