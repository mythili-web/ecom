import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ResponseTemplateDetailComponent } from './response-template-detail.component';

describe('ResponseTemplate Management Detail Component', () => {
  let comp: ResponseTemplateDetailComponent;
  let fixture: ComponentFixture<ResponseTemplateDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ResponseTemplateDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ responseTemplate: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ResponseTemplateDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ResponseTemplateDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load responseTemplate on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.responseTemplate).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
