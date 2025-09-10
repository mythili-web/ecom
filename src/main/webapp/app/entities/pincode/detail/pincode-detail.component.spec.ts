import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { PincodeDetailComponent } from './pincode-detail.component';

describe('Pincode Management Detail Component', () => {
  let comp: PincodeDetailComponent;
  let fixture: ComponentFixture<PincodeDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PincodeDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ pincode: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(PincodeDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(PincodeDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load pincode on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.pincode).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
