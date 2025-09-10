import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../support-agent.test-samples';

import { SupportAgentFormService } from './support-agent-form.service';

describe('SupportAgent Form Service', () => {
  let service: SupportAgentFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SupportAgentFormService);
  });

  describe('Service methods', () => {
    describe('createSupportAgentFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSupportAgentFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            firstName: expect.any(Object),
            lastName: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            skills: expect.any(Object),
            languages: expect.any(Object),
            specializations: expect.any(Object),
            maxConcurrentTickets: expect.any(Object),
            currentTicketCount: expect.any(Object),
            status: expect.any(Object),
            shift: expect.any(Object),
            timezone: expect.any(Object),
            averageResolutionTime: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            totalTicketsResolved: expect.any(Object),
            escalationRate: expect.any(Object),
            hireDate: expect.any(Object),
            lastLoginDate: expect.any(Object),
            isOnline: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            geoLocationIds: expect.any(Object),
            user: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            team: expect.any(Object),
            team: expect.any(Object),
          })
        );
      });

      it('passing ISupportAgent should create a new form with FormGroup', () => {
        const formGroup = service.createSupportAgentFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            firstName: expect.any(Object),
            lastName: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            skills: expect.any(Object),
            languages: expect.any(Object),
            specializations: expect.any(Object),
            maxConcurrentTickets: expect.any(Object),
            currentTicketCount: expect.any(Object),
            status: expect.any(Object),
            shift: expect.any(Object),
            timezone: expect.any(Object),
            averageResolutionTime: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            totalTicketsResolved: expect.any(Object),
            escalationRate: expect.any(Object),
            hireDate: expect.any(Object),
            lastLoginDate: expect.any(Object),
            isOnline: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            geoLocationIds: expect.any(Object),
            user: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            team: expect.any(Object),
            team: expect.any(Object),
          })
        );
      });
    });

    describe('getSupportAgent', () => {
      it('should return NewSupportAgent for default SupportAgent initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createSupportAgentFormGroup(sampleWithNewData);

        const supportAgent = service.getSupportAgent(formGroup) as any;

        expect(supportAgent).toMatchObject(sampleWithNewData);
      });

      it('should return NewSupportAgent for empty SupportAgent initial value', () => {
        const formGroup = service.createSupportAgentFormGroup();

        const supportAgent = service.getSupportAgent(formGroup) as any;

        expect(supportAgent).toMatchObject({});
      });

      it('should return ISupportAgent', () => {
        const formGroup = service.createSupportAgentFormGroup(sampleWithRequiredData);

        const supportAgent = service.getSupportAgent(formGroup) as any;

        expect(supportAgent).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISupportAgent should not enable id FormControl', () => {
        const formGroup = service.createSupportAgentFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSupportAgent should disable id FormControl', () => {
        const formGroup = service.createSupportAgentFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
