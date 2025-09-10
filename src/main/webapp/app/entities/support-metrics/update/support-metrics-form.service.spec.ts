import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../support-metrics.test-samples';

import { SupportMetricsFormService } from './support-metrics-form.service';

describe('SupportMetrics Form Service', () => {
  let service: SupportMetricsFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SupportMetricsFormService);
  });

  describe('Service methods', () => {
    describe('createSupportMetricsFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSupportMetricsFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            metricDate: expect.any(Object),
            totalTickets: expect.any(Object),
            resolvedTickets: expect.any(Object),
            pendingTickets: expect.any(Object),
            escalatedTickets: expect.any(Object),
            averageResolutionTime: expect.any(Object),
            averageResponseTime: expect.any(Object),
            firstContactResolutionRate: expect.any(Object),
            customerSatisfactionScore: expect.any(Object),
            chatSessions: expect.any(Object),
            averageChatDuration: expect.any(Object),
            chatAbandonmentRate: expect.any(Object),
            kbArticleViews: expect.any(Object),
            kbArticleRating: expect.any(Object),
            createdDate: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            agent: expect.any(Object),
            team: expect.any(Object),
          })
        );
      });

      it('passing ISupportMetrics should create a new form with FormGroup', () => {
        const formGroup = service.createSupportMetricsFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            metricDate: expect.any(Object),
            totalTickets: expect.any(Object),
            resolvedTickets: expect.any(Object),
            pendingTickets: expect.any(Object),
            escalatedTickets: expect.any(Object),
            averageResolutionTime: expect.any(Object),
            averageResponseTime: expect.any(Object),
            firstContactResolutionRate: expect.any(Object),
            customerSatisfactionScore: expect.any(Object),
            chatSessions: expect.any(Object),
            averageChatDuration: expect.any(Object),
            chatAbandonmentRate: expect.any(Object),
            kbArticleViews: expect.any(Object),
            kbArticleRating: expect.any(Object),
            createdDate: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            agent: expect.any(Object),
            team: expect.any(Object),
          })
        );
      });
    });

    describe('getSupportMetrics', () => {
      it('should return NewSupportMetrics for default SupportMetrics initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createSupportMetricsFormGroup(sampleWithNewData);

        const supportMetrics = service.getSupportMetrics(formGroup) as any;

        expect(supportMetrics).toMatchObject(sampleWithNewData);
      });

      it('should return NewSupportMetrics for empty SupportMetrics initial value', () => {
        const formGroup = service.createSupportMetricsFormGroup();

        const supportMetrics = service.getSupportMetrics(formGroup) as any;

        expect(supportMetrics).toMatchObject({});
      });

      it('should return ISupportMetrics', () => {
        const formGroup = service.createSupportMetricsFormGroup(sampleWithRequiredData);

        const supportMetrics = service.getSupportMetrics(formGroup) as any;

        expect(supportMetrics).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISupportMetrics should not enable id FormControl', () => {
        const formGroup = service.createSupportMetricsFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSupportMetrics should disable id FormControl', () => {
        const formGroup = service.createSupportMetricsFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
