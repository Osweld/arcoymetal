import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AttendanceFormComponent } from './attendance-form.component';

describe('AttendanceFormComponent', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AttendanceFormComponent],
      providers: [
        provideRouter([{ path: 'attendance', component: AttendanceFormComponent }]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should load employees with valid page size (<= 100) and render options in selector', () => {
    const fixture = TestBed.createComponent(AttendanceFormComponent);
    fixture.detectChanges();

    const empReq = httpMock.expectOne(
      (r) => r.url === '/api/v1/employees' && r.params.get('page') === '0' && r.params.get('size') === '100'
    );
    empReq.flush({
      content: [
        {
          employeeId: 'emp-1',
          firstName: 'Juan',
          lastName: 'Perez',
          dui: '061234567',
        },
      ],
      page: 0,
      size: 100,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true,
    });

    fixture.detectChanges();
    const options = Array.from(
      fixture.nativeElement.querySelectorAll('#employeeId option') as NodeListOf<HTMLOptionElement>
    );
    expect(options.length).toBe(2);
    expect(options[1].textContent).toContain('Juan Perez');
  });

  it('should submit date range to /range endpoint for MEDICAL_INCAPACITY', () => {
    const fixture = TestBed.createComponent(AttendanceFormComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    httpMock.expectOne((r) => r.url === '/api/v1/employees').flush({
      content: [{ employeeId: 'emp-1', firstName: 'Juan', lastName: 'Perez', dui: '061234567' }],
      page: 0,
      size: 100,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true,
    });

    component.form.patchValue({
      employeeId: 'emp-1',
      incidentType: 'MEDICAL_INCAPACITY',
      incidentDate: '2026-06-14',
      endDate: '2026-06-16',
      referenceDocument: 'ISSS-771',
    });
    component.onIncidentTypeChange();
    component.form.patchValue({ incidentDate: '2026-06-14', endDate: '2026-06-16' });
    component.onStartDateChange();
    component.onEndDateChange();

    expect(component.isDateRangeMode()).toBe(true);
    expect(component.rangeDaysCount()).toBe(3);

    component.onSubmit();

    const rangeReq = httpMock.expectOne('/api/v1/attendance-incidents/range');
    expect(rangeReq.request.method).toBe('POST');
    expect(rangeReq.request.body).toEqual({
      employeeId: 'emp-1',
      startDate: '2026-06-14',
      endDate: '2026-06-16',
      incidentType: 'MEDICAL_INCAPACITY',
      referenceDocument: 'ISSS-771',
      notes: null,
    });
    rangeReq.flush([{}, {}, {}]);
  });
});
