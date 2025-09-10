import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../app-configuration.test-samples';

import { AppConfigurationFormService } from './app-configuration-form.service';

describe('AppConfiguration Form Service', () => {
  let service: AppConfigurationFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AppConfigurationFormService);
  });

  describe('Service methods', () => {
    describe('createAppConfigurationFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAppConfigurationFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            key: expect.any(Object),
            value: expect.any(Object),
            description: expect.any(Object),
            category: expect.any(Object),
            isPublic: expect.any(Object),
            dataType: expect.any(Object),
            validation: expect.any(Object),
            defaultValue: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
          })
        );
      });

      it('passing IAppConfiguration should create a new form with FormGroup', () => {
        const formGroup = service.createAppConfigurationFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            key: expect.any(Object),
            value: expect.any(Object),
            description: expect.any(Object),
            category: expect.any(Object),
            isPublic: expect.any(Object),
            dataType: expect.any(Object),
            validation: expect.any(Object),
            defaultValue: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
          })
        );
      });
    });

    describe('getAppConfiguration', () => {
      it('should return NewAppConfiguration for default AppConfiguration initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createAppConfigurationFormGroup(sampleWithNewData);

        const appConfiguration = service.getAppConfiguration(formGroup) as any;

        expect(appConfiguration).toMatchObject(sampleWithNewData);
      });

      it('should return NewAppConfiguration for empty AppConfiguration initial value', () => {
        const formGroup = service.createAppConfigurationFormGroup();

        const appConfiguration = service.getAppConfiguration(formGroup) as any;

        expect(appConfiguration).toMatchObject({});
      });

      it('should return IAppConfiguration', () => {
        const formGroup = service.createAppConfigurationFormGroup(sampleWithRequiredData);

        const appConfiguration = service.getAppConfiguration(formGroup) as any;

        expect(appConfiguration).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAppConfiguration should not enable id FormControl', () => {
        const formGroup = service.createAppConfigurationFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAppConfiguration should disable id FormControl', () => {
        const formGroup = service.createAppConfigurationFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
