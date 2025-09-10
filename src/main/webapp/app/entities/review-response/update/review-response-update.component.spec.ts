import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ReviewResponseFormService } from './review-response-form.service';
import { ReviewResponseService } from '../service/review-response.service';
import { IReviewResponse } from '../review-response.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IReview } from 'app/entities/review/review.model';
import { ReviewService } from 'app/entities/review/service/review.service';

import { ReviewResponseUpdateComponent } from './review-response-update.component';

describe('ReviewResponse Management Update Component', () => {
  let comp: ReviewResponseUpdateComponent;
  let fixture: ComponentFixture<ReviewResponseUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let reviewResponseFormService: ReviewResponseFormService;
  let reviewResponseService: ReviewResponseService;
  let userProfileService: UserProfileService;
  let reviewService: ReviewService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ReviewResponseUpdateComponent],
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
      .overrideTemplate(ReviewResponseUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ReviewResponseUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    reviewResponseFormService = TestBed.inject(ReviewResponseFormService);
    reviewResponseService = TestBed.inject(ReviewResponseService);
    userProfileService = TestBed.inject(UserProfileService);
    reviewService = TestBed.inject(ReviewService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call UserProfile query and add missing value', () => {
      const reviewResponse: IReviewResponse = { id: 456 };
      const user: IUserProfile = { id: 25781 };
      reviewResponse.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 50693 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ reviewResponse });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Review query and add missing value', () => {
      const reviewResponse: IReviewResponse = { id: 456 };
      const review: IReview = { id: 41716 };
      reviewResponse.review = review;

      const reviewCollection: IReview[] = [{ id: 45956 }];
      jest.spyOn(reviewService, 'query').mockReturnValue(of(new HttpResponse({ body: reviewCollection })));
      const additionalReviews = [review];
      const expectedCollection: IReview[] = [...additionalReviews, ...reviewCollection];
      jest.spyOn(reviewService, 'addReviewToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ reviewResponse });
      comp.ngOnInit();

      expect(reviewService.query).toHaveBeenCalled();
      expect(reviewService.addReviewToCollectionIfMissing).toHaveBeenCalledWith(
        reviewCollection,
        ...additionalReviews.map(expect.objectContaining)
      );
      expect(comp.reviewsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const reviewResponse: IReviewResponse = { id: 456 };
      const user: IUserProfile = { id: 40270 };
      reviewResponse.user = user;
      const review: IReview = { id: 86337 };
      reviewResponse.review = review;

      activatedRoute.data = of({ reviewResponse });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.reviewsSharedCollection).toContain(review);
      expect(comp.reviewResponse).toEqual(reviewResponse);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReviewResponse>>();
      const reviewResponse = { id: 123 };
      jest.spyOn(reviewResponseFormService, 'getReviewResponse').mockReturnValue(reviewResponse);
      jest.spyOn(reviewResponseService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ reviewResponse });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: reviewResponse }));
      saveSubject.complete();

      // THEN
      expect(reviewResponseFormService.getReviewResponse).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(reviewResponseService.update).toHaveBeenCalledWith(expect.objectContaining(reviewResponse));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReviewResponse>>();
      const reviewResponse = { id: 123 };
      jest.spyOn(reviewResponseFormService, 'getReviewResponse').mockReturnValue({ id: null });
      jest.spyOn(reviewResponseService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ reviewResponse: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: reviewResponse }));
      saveSubject.complete();

      // THEN
      expect(reviewResponseFormService.getReviewResponse).toHaveBeenCalled();
      expect(reviewResponseService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReviewResponse>>();
      const reviewResponse = { id: 123 };
      jest.spyOn(reviewResponseService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ reviewResponse });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(reviewResponseService.update).toHaveBeenCalled();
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

    describe('compareReview', () => {
      it('Should forward to reviewService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(reviewService, 'compareReview');
        comp.compareReview(entity, entity2);
        expect(reviewService.compareReview).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
