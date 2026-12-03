import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { HolidayService } from './holiday.service';

describe('HolidayService', () => {
  let service: HolidayService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(HolidayService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should list holidays filtered by year', () => {
    service.listHolidays(2026).subscribe((holidays) => {
      expect(holidays).toHaveLength(1);
    });

    const req = httpMock.expectOne('/api/v1/holidays?year=2026');
    expect(req.request.method).toBe('GET');
    req.flush([
      {
        id: 'h-1',
        holidayDate: '2026-05-01',
        name: 'Día del Trabajo',
        description: null,
      },
    ]);
  });

  it('should create and delete a holiday', () => {
    service
      .createHoliday({ holidayDate: '2026-04-03', name: 'Viernes Santo', description: 'Móvil' })
      .subscribe();
    const createReq = httpMock.expectOne('/api/v1/holidays');
    expect(createReq.request.method).toBe('POST');
    createReq.flush({ id: 'h-2', holidayDate: '2026-04-03', name: 'Viernes Santo', description: 'Móvil' });

    service.deleteHoliday('h-2').subscribe();
    const deleteReq = httpMock.expectOne('/api/v1/holidays/h-2');
    expect(deleteReq.request.method).toBe('DELETE');
    deleteReq.flush(null);
  });
});
