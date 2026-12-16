import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PayrollService } from './payroll.service';

describe('PayrollService', () => {
  let service: PayrollService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PayrollService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should list payroll runs with optional filters', () => {
    service
      .list(0, 15, { status: 'DRAFT', frequency: 'BIWEEKLY', year: 2026 })
      .subscribe((response) => {
        expect(response.totalElements).toBe(1);
      });

    const req = httpMock.expectOne(
      (r) =>
        r.url === '/api/v1/payrolls' &&
        r.params.get('page') === '0' &&
        r.params.get('size') === '15' &&
        r.params.get('status') === 'DRAFT' &&
        r.params.get('frequency') === 'BIWEEKLY' &&
        r.params.get('year') === '2026'
    );
    expect(req.request.method).toBe('GET');
    req.flush({
      content: [],
      page: 0,
      size: 15,
      totalElements: 1,
      totalPages: 1,
      hasNext: false,
      hasPrevious: false,
    });
  });

  it('should create a draft payroll run via POST', () => {
    service
      .create({
        periodStart: '2026-08-01',
        periodEnd: '2026-08-15',
        frequency: 'BIWEEKLY',
        description: 'Primera quincena agosto 2026',
      })
      .subscribe((detail) => {
        expect(detail.status).toBe('DRAFT');
      });

    const req = httpMock.expectOne('/api/v1/payrolls');
    expect(req.request.method).toBe('POST');
    expect(req.request.body.frequency).toBe('BIWEEKLY');
    req.flush({ id: 'run-1', status: 'DRAFT', items: [] });
  });

  it('should fetch payroll run detail and item breakdown', () => {
    service.getDetail('run-1').subscribe();
    const detailReq = httpMock.expectOne('/api/v1/payrolls/run-1');
    expect(detailReq.request.method).toBe('GET');
    detailReq.flush({ id: 'run-1', items: [] });

    service.getItemDetail('run-1', 'item-1').subscribe();
    const itemReq = httpMock.expectOne('/api/v1/payrolls/run-1/items/item-1');
    expect(itemReq.request.method).toBe('GET');
    itemReq.flush({ id: 'item-1', lineItems: [] });
  });

  it('should recalculate and finalize payroll runs via POST endpoints', () => {
    service.recalculate('run-1').subscribe();
    const recalcReq = httpMock.expectOne('/api/v1/payrolls/run-1/recalculate');
    expect(recalcReq.request.method).toBe('POST');
    recalcReq.flush({ id: 'run-1', status: 'DRAFT', items: [] });

    service.finalizeRun('run-1').subscribe();
    const finalizeReq = httpMock.expectOne('/api/v1/payrolls/run-1/finalize');
    expect(finalizeReq.request.method).toBe('POST');
    finalizeReq.flush({ id: 'run-1', status: 'FINALIZED', items: [] });
  });

  it('should list, create, and cancel salary advances via /advances endpoints', () => {
    service.listAdvances(0, 20, { status: 'PENDING' }).subscribe((res) => {
      expect(res.totalElements).toBe(0);
    });
    const listReq = httpMock.expectOne(
      (r) =>
        r.url === '/api/v1/payrolls/advances' &&
        r.params.get('status') === 'PENDING' &&
        r.params.get('page') === '0'
    );
    expect(listReq.request.method).toBe('GET');
    listReq.flush({
      content: [],
      page: 0,
      size: 20,
      totalElements: 0,
      totalPages: 0,
      hasNext: false,
      hasPrevious: false,
    });

    service
      .createAdvance({
        employeeId: 'emp-1',
        advanceDate: '2026-12-05',
        amount: 75,
        notes: 'Anticipo',
      })
      .subscribe();
    const createReq = httpMock.expectOne('/api/v1/payrolls/advances');
    expect(createReq.request.method).toBe('POST');
    expect(createReq.request.body.amount).toBe(75);
    createReq.flush({ id: 'adv-1', status: 'PENDING' });

    service.cancelAdvance('adv-1', 'Duplicado').subscribe();
    const cancelReq = httpMock.expectOne('/api/v1/payrolls/advances/adv-1/cancel');
    expect(cancelReq.request.method).toBe('POST');
    expect(cancelReq.request.body).toEqual({ reason: 'Duplicado' });
    cancelReq.flush({ id: 'adv-1', status: 'CANCELLED' });
  });
});
