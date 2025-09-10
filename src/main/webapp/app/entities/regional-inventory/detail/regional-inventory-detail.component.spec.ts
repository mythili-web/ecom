import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { RegionalInventoryDetailComponent } from './regional-inventory-detail.component';

describe('RegionalInventory Management Detail Component', () => {
  let comp: RegionalInventoryDetailComponent;
  let fixture: ComponentFixture<RegionalInventoryDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [RegionalInventoryDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ regionalInventory: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(RegionalInventoryDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(RegionalInventoryDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load regionalInventory on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.regionalInventory).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
