import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../support-team.test-samples';

import { SupportTeamFormService } from './support-team-form.service';

describe('SupportTeam Form Service', () => {
  let service: SupportTeamFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SupportTeamFormService);
  });

  describe('Service methods', () => {
    describe('createSupportTeamFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSupportTeamFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            teamName: expect.any(Object),
            description: expect.any(Object),
            teamType: expect.any(Object),
            maxMembers: expect.any(Object),
            currentMemberCount: expect.any(Object),
            managerIds: expect.any(Object),
            skills: expect.any(Object),
            categories: expect.any(Object),
            operatingHours: expect.any(Object),
            averageResolutionTime: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            geoLocationIds: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
          })
        );
      });

      it('passing ISupportTeam should create a new form with FormGroup', () => {
        const formGroup = service.createSupportTeamFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            teamName: expect.any(Object),
            description: expect.any(Object),
            teamType: expect.any(Object),
            maxMembers: expect.any(Object),
            currentMemberCount: expect.any(Object),
            managerIds: expect.any(Object),
            skills: expect.any(Object),
            categories: expect.any(Object),
            operatingHours: expect.any(Object),
            averageResolutionTime: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            geoLocationIds: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
          })
        );
      });
    });

    describe('getSupportTeam', () => {
      it('should return NewSupportTeam for default SupportTeam initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createSupportTeamFormGroup(sampleWithNewData);

        const supportTeam = service.getSupportTeam(formGroup) as any;

        expect(supportTeam).toMatchObject(sampleWithNewData);
      });

      it('should return NewSupportTeam for empty SupportTeam initial value', () => {
        const formGroup = service.createSupportTeamFormGroup();

        const supportTeam = service.getSupportTeam(formGroup) as any;

        expect(supportTeam).toMatchObject({});
      });

      it('should return ISupportTeam', () => {
        const formGroup = service.createSupportTeamFormGroup(sampleWithRequiredData);

        const supportTeam = service.getSupportTeam(formGroup) as any;

        expect(supportTeam).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISupportTeam should not enable id FormControl', () => {
        const formGroup = service.createSupportTeamFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSupportTeam should disable id FormControl', () => {
        const formGroup = service.createSupportTeamFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
