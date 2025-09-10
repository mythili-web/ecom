import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { SecurityLevelDetailComponent } from './security-level-detail.component';

describe('SecurityLevel Management Detail Component', () => {
  let comp: SecurityLevelDetailComponent;
  let fixture: ComponentFixture<SecurityLevelDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [SecurityLevelDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ securityLevel: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(SecurityLevelDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(SecurityLevelDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load securityLevel on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.securityLevel).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
