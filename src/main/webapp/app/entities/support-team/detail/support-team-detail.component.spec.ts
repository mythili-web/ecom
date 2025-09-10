import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { SupportTeamDetailComponent } from './support-team-detail.component';

describe('SupportTeam Management Detail Component', () => {
  let comp: SupportTeamDetailComponent;
  let fixture: ComponentFixture<SupportTeamDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [SupportTeamDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ supportTeam: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(SupportTeamDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(SupportTeamDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load supportTeam on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.supportTeam).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
