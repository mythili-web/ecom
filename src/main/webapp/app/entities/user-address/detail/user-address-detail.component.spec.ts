import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { UserAddressDetailComponent } from './user-address-detail.component';

describe('UserAddress Management Detail Component', () => {
  let comp: UserAddressDetailComponent;
  let fixture: ComponentFixture<UserAddressDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [UserAddressDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ userAddress: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(UserAddressDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(UserAddressDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load userAddress on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.userAddress).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
