import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../security-level.test-samples';

import { SecurityLevelFormService } from './security-level-form.service';

describe('SecurityLevel Form Service', () => {
  let service: SecurityLevelFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SecurityLevelFormService);
  });

  describe('Service methods', () => {
    describe('createSecurityLevelFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSecurityLevelFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            requirementsList: expect.any(Object),
            riskScore: expect.any(Object),
            isActive: expect.any(Object),
            sortOrder: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
          })
        );
      });

      it('passing ISecurityLevel should create a new form with FormGroup', () => {
        const formGroup = service.createSecurityLevelFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            requirementsList: expect.any(Object),
            riskScore: expect.any(Object),
            isActive: expect.any(Object),
            sortOrder: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
          })
        );
      });
    });

    describe('getSecurityLevel', () => {
      it('should return NewSecurityLevel for default SecurityLevel initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createSecurityLevelFormGroup(sampleWithNewData);

        const securityLevel = service.getSecurityLevel(formGroup) as any;

        expect(securityLevel).toMatchObject(sampleWithNewData);
      });

      it('should return NewSecurityLevel for empty SecurityLevel initial value', () => {
        const formGroup = service.createSecurityLevelFormGroup();

        const securityLevel = service.getSecurityLevel(formGroup) as any;

        expect(securityLevel).toMatchObject({});
      });

      it('should return ISecurityLevel', () => {
        const formGroup = service.createSecurityLevelFormGroup(sampleWithRequiredData);

        const securityLevel = service.getSecurityLevel(formGroup) as any;

        expect(securityLevel).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISecurityLevel should not enable id FormControl', () => {
        const formGroup = service.createSecurityLevelFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSecurityLevel should disable id FormControl', () => {
        const formGroup = service.createSecurityLevelFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
