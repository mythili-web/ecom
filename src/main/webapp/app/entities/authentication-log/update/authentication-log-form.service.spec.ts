import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../authentication-log.test-samples';

import { AuthenticationLogFormService } from './authentication-log-form.service';

describe('AuthenticationLog Form Service', () => {
  let service: AuthenticationLogFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AuthenticationLogFormService);
  });

  describe('Service methods', () => {
    describe('createAuthenticationLogFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAuthenticationLogFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            username: expect.any(Object),
            authMethod: expect.any(Object),
            provider: expect.any(Object),
            status: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            location: expect.any(Object),
            deviceInfo: expect.any(Object),
            failureReason: expect.any(Object),
            sessionId: expect.any(Object),
            attemptedAt: expect.any(Object),
            completedAt: expect.any(Object),
            isSuccessful: expect.any(Object),
            twoFactorUsed: expect.any(Object),
            riskScore: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            country: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            user: expect.any(Object),
          })
        );
      });

      it('passing IAuthenticationLog should create a new form with FormGroup', () => {
        const formGroup = service.createAuthenticationLogFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            username: expect.any(Object),
            authMethod: expect.any(Object),
            provider: expect.any(Object),
            status: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            location: expect.any(Object),
            deviceInfo: expect.any(Object),
            failureReason: expect.any(Object),
            sessionId: expect.any(Object),
            attemptedAt: expect.any(Object),
            completedAt: expect.any(Object),
            isSuccessful: expect.any(Object),
            twoFactorUsed: expect.any(Object),
            riskScore: expect.any(Object),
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

    describe('getAuthenticationLog', () => {
      it('should return NewAuthenticationLog for default AuthenticationLog initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createAuthenticationLogFormGroup(sampleWithNewData);

        const authenticationLog = service.getAuthenticationLog(formGroup) as any;

        expect(authenticationLog).toMatchObject(sampleWithNewData);
      });

      it('should return NewAuthenticationLog for empty AuthenticationLog initial value', () => {
        const formGroup = service.createAuthenticationLogFormGroup();

        const authenticationLog = service.getAuthenticationLog(formGroup) as any;

        expect(authenticationLog).toMatchObject({});
      });

      it('should return IAuthenticationLog', () => {
        const formGroup = service.createAuthenticationLogFormGroup(sampleWithRequiredData);

        const authenticationLog = service.getAuthenticationLog(formGroup) as any;

        expect(authenticationLog).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAuthenticationLog should not enable id FormControl', () => {
        const formGroup = service.createAuthenticationLogFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAuthenticationLog should disable id FormControl', () => {
        const formGroup = service.createAuthenticationLogFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
