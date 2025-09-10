import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { SearchQueryFormService } from './search-query-form.service';
import { SearchQueryService } from '../service/search-query.service';
import { ISearchQuery } from '../search-query.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { SearchQueryUpdateComponent } from './search-query-update.component';

describe('SearchQuery Management Update Component', () => {
  let comp: SearchQueryUpdateComponent;
  let fixture: ComponentFixture<SearchQueryUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let searchQueryFormService: SearchQueryFormService;
  let searchQueryService: SearchQueryService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [SearchQueryUpdateComponent],
      providers: [
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(SearchQueryUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(SearchQueryUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    searchQueryFormService = TestBed.inject(SearchQueryFormService);
    searchQueryService = TestBed.inject(SearchQueryService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call UserProfile query and add missing value', () => {
      const searchQuery: ISearchQuery = { id: 456 };
      const user: IUserProfile = { id: 4339 };
      searchQuery.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 99751 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ searchQuery });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const searchQuery: ISearchQuery = { id: 456 };
      const user: IUserProfile = { id: 64204 };
      searchQuery.user = user;

      activatedRoute.data = of({ searchQuery });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.searchQuery).toEqual(searchQuery);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISearchQuery>>();
      const searchQuery = { id: 123 };
      jest.spyOn(searchQueryFormService, 'getSearchQuery').mockReturnValue(searchQuery);
      jest.spyOn(searchQueryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ searchQuery });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: searchQuery }));
      saveSubject.complete();

      // THEN
      expect(searchQueryFormService.getSearchQuery).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(searchQueryService.update).toHaveBeenCalledWith(expect.objectContaining(searchQuery));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISearchQuery>>();
      const searchQuery = { id: 123 };
      jest.spyOn(searchQueryFormService, 'getSearchQuery').mockReturnValue({ id: null });
      jest.spyOn(searchQueryService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ searchQuery: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: searchQuery }));
      saveSubject.complete();

      // THEN
      expect(searchQueryFormService.getSearchQuery).toHaveBeenCalled();
      expect(searchQueryService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISearchQuery>>();
      const searchQuery = { id: 123 };
      jest.spyOn(searchQueryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ searchQuery });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(searchQueryService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUserProfile', () => {
      it('Should forward to userProfileService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userProfileService, 'compareUserProfile');
        comp.compareUserProfile(entity, entity2);
        expect(userProfileService.compareUserProfile).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
