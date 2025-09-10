import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpHeaders, HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { NotificationTemplateService } from '../service/notification-template.service';

import { NotificationTemplateComponent } from './notification-template.component';

describe('NotificationTemplate Management Component', () => {
  let comp: NotificationTemplateComponent;
  let fixture: ComponentFixture<NotificationTemplateComponent>;
  let service: NotificationTemplateService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [
        RouterTestingModule.withRoutes([{ path: 'notification-template', component: NotificationTemplateComponent }]),
        HttpClientTestingModule,
      ],
      declarations: [NotificationTemplateComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            data: of({
              defaultSort: 'id,asc',
            }),
            queryParamMap: of(
              jest.requireActual('@angular/router').convertToParamMap({
                page: '1',
                size: '1',
                sort: 'id,desc',
              })
            ),
            snapshot: { queryParams: {} },
          },
        },
      ],
    })
      .overrideTemplate(NotificationTemplateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(NotificationTemplateComponent);
    comp = fixture.componentInstance;
    service = TestBed.inject(NotificationTemplateService);

    const headers = new HttpHeaders();
    jest.spyOn(service, 'query').mockReturnValue(
      of(
        new HttpResponse({
          body: [{ id: 123 }],
          headers,
        })
      )
    );
  });

  it('Should call load all on init', () => {
    // WHEN
    comp.ngOnInit();

    // THEN
    expect(service.query).toHaveBeenCalled();
    expect(comp.notificationTemplates?.[0]).toEqual(expect.objectContaining({ id: 123 }));
  });

  describe('trackId', () => {
    it('Should forward to notificationTemplateService', () => {
      const entity = { id: 123 };
      jest.spyOn(service, 'getNotificationTemplateIdentifier');
      const id = comp.trackId(0, entity);
      expect(service.getNotificationTemplateIdentifier).toHaveBeenCalledWith(entity);
      expect(id).toBe(entity.id);
    });
  });
});
