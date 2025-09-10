import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { SupportTicketDetailComponent } from './support-ticket-detail.component';

describe('SupportTicket Management Detail Component', () => {
  let comp: SupportTicketDetailComponent;
  let fixture: ComponentFixture<SupportTicketDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [SupportTicketDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ supportTicket: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(SupportTicketDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(SupportTicketDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load supportTicket on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.supportTicket).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
