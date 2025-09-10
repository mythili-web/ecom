import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { AuthenticationLogDetailComponent } from './authentication-log-detail.component';

describe('AuthenticationLog Management Detail Component', () => {
  let comp: AuthenticationLogDetailComponent;
  let fixture: ComponentFixture<AuthenticationLogDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [AuthenticationLogDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ authenticationLog: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(AuthenticationLogDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(AuthenticationLogDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load authenticationLog on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.authenticationLog).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
