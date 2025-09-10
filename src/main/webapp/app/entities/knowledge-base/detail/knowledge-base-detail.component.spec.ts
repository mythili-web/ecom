import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { KnowledgeBaseDetailComponent } from './knowledge-base-detail.component';

describe('KnowledgeBase Management Detail Component', () => {
  let comp: KnowledgeBaseDetailComponent;
  let fixture: ComponentFixture<KnowledgeBaseDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [KnowledgeBaseDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ knowledgeBase: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(KnowledgeBaseDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(KnowledgeBaseDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load knowledgeBase on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.knowledgeBase).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
