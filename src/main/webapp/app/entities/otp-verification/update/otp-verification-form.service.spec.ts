import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../otp-verification.test-samples';

import { OtpVerificationFormService } from './otp-verification-form.service';

describe('OtpVerification Form Service', () => {
  let service: OtpVerificationFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(OtpVerificationFormService);
  });

  describe('Service methods', () => {
    describe('createOtpVerificationFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createOtpVerificationFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            identifier: expect.any(Object),
            otp: expect.any(Object),
            otpType: expect.any(Object),
            purpose: expect.any(Object),
            isUsed: expect.any(Object),
            attemptsCount: expect.any(Object),
            maxAttempts: expect.any(Object),
            generatedAt: expect.any(Object),
            expiresAt: expect.any(Object),
            verifiedAt: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            deviceFingerprint: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            country: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            user: expect.any(Object),
          })
        );
      });

      it('passing IOtpVerification should create a new form with FormGroup', () => {
        const formGroup = service.createOtpVerificationFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            identifier: expect.any(Object),
            otp: expect.any(Object),
            otpType: expect.any(Object),
            purpose: expect.any(Object),
            isUsed: expect.any(Object),
            attemptsCount: expect.any(Object),
            maxAttempts: expect.any(Object),
            generatedAt: expect.any(Object),
            expiresAt: expect.any(Object),
            verifiedAt: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            deviceFingerprint: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            country: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            user: expect.any(Object),
          })
        );
      });
    });

    describe('getOtpVerification', () => {
      it('should return NewOtpVerification for default OtpVerification initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createOtpVerificationFormGroup(sampleWithNewData);

        const otpVerification = service.getOtpVerification(formGroup) as any;

        expect(otpVerification).toMatchObject(sampleWithNewData);
      });

      it('should return NewOtpVerification for empty OtpVerification initial value', () => {
        const formGroup = service.createOtpVerificationFormGroup();

        const otpVerification = service.getOtpVerification(formGroup) as any;

        expect(otpVerification).toMatchObject({});
      });

      it('should return IOtpVerification', () => {
        const formGroup = service.createOtpVerificationFormGroup(sampleWithRequiredData);

        const otpVerification = service.getOtpVerification(formGroup) as any;

        expect(otpVerification).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IOtpVerification should not enable id FormControl', () => {
        const formGroup = service.createOtpVerificationFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewOtpVerification should disable id FormControl', () => {
        const formGroup = service.createOtpVerificationFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
