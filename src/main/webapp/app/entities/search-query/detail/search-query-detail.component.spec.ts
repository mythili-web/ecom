import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { SearchQueryDetailComponent } from './search-query-detail.component';

describe('SearchQuery Management Detail Component', () => {
  let comp: SearchQueryDetailComponent;
  let fixture: ComponentFixture<SearchQueryDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [SearchQueryDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ searchQuery: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(SearchQueryDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(SearchQueryDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load searchQuery on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.searchQuery).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
