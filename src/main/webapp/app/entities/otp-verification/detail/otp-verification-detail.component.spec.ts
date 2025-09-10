import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { OtpVerificationDetailComponent } from './otp-verification-detail.component';

describe('OtpVerification Management Detail Component', () => {
  let comp: OtpVerificationDetailComponent;
  let fixture: ComponentFixture<OtpVerificationDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [OtpVerificationDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ otpVerification: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(OtpVerificationDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(OtpVerificationDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load otpVerification on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.otpVerification).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
