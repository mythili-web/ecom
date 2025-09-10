import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { GiftCardDesignFormService } from './gift-card-design-form.service';
import { GiftCardDesignService } from '../service/gift-card-design.service';
import { IGiftCardDesign } from '../gift-card-design.model';
import { IGiftCard } from 'app/entities/gift-card/gift-card.model';
import { GiftCardService } from 'app/entities/gift-card/service/gift-card.service';

import { GiftCardDesignUpdateComponent } from './gift-card-design-update.component';

describe('GiftCardDesign Management Update Component', () => {
  let comp: GiftCardDesignUpdateComponent;
  let fixture: ComponentFixture<GiftCardDesignUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let giftCardDesignFormService: GiftCardDesignFormService;
  let giftCardDesignService: GiftCardDesignService;
  let giftCardService: GiftCardService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [GiftCardDesignUpdateComponent],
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
      .overrideTemplate(GiftCardDesignUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(GiftCardDesignUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    giftCardDesignFormService = TestBed.inject(GiftCardDesignFormService);
    giftCardDesignService = TestBed.inject(GiftCardDesignService);
    giftCardService = TestBed.inject(GiftCardService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call GiftCard query and add missing value', () => {
      const giftCardDesign: IGiftCardDesign = { id: 456 };
      const giftCard: IGiftCard = { id: 56203 };
      giftCardDesign.giftCard = giftCard;

      const giftCardCollection: IGiftCard[] = [{ id: 84729 }];
      jest.spyOn(giftCardService, 'query').mockReturnValue(of(new HttpResponse({ body: giftCardCollection })));
      const additionalGiftCards = [giftCard];
      const expectedCollection: IGiftCard[] = [...additionalGiftCards, ...giftCardCollection];
      jest.spyOn(giftCardService, 'addGiftCardToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ giftCardDesign });
      comp.ngOnInit();

      expect(giftCardService.query).toHaveBeenCalled();
      expect(giftCardService.addGiftCardToCollectionIfMissing).toHaveBeenCalledWith(
        giftCardCollection,
        ...additionalGiftCards.map(expect.objectContaining)
      );
      expect(comp.giftCardsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const giftCardDesign: IGiftCardDesign = { id: 456 };
      const giftCard: IGiftCard = { id: 65289 };
      giftCardDesign.giftCard = giftCard;

      activatedRoute.data = of({ giftCardDesign });
      comp.ngOnInit();

      expect(comp.giftCardsSharedCollection).toContain(giftCard);
      expect(comp.giftCardDesign).toEqual(giftCardDesign);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCardDesign>>();
      const giftCardDesign = { id: 123 };
      jest.spyOn(giftCardDesignFormService, 'getGiftCardDesign').mockReturnValue(giftCardDesign);
      jest.spyOn(giftCardDesignService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCardDesign });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: giftCardDesign }));
      saveSubject.complete();

      // THEN
      expect(giftCardDesignFormService.getGiftCardDesign).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(giftCardDesignService.update).toHaveBeenCalledWith(expect.objectContaining(giftCardDesign));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCardDesign>>();
      const giftCardDesign = { id: 123 };
      jest.spyOn(giftCardDesignFormService, 'getGiftCardDesign').mockReturnValue({ id: null });
      jest.spyOn(giftCardDesignService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCardDesign: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: giftCardDesign }));
      saveSubject.complete();

      // THEN
      expect(giftCardDesignFormService.getGiftCardDesign).toHaveBeenCalled();
      expect(giftCardDesignService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCardDesign>>();
      const giftCardDesign = { id: 123 };
      jest.spyOn(giftCardDesignService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCardDesign });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(giftCardDesignService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareGiftCard', () => {
      it('Should forward to giftCardService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(giftCardService, 'compareGiftCard');
        comp.compareGiftCard(entity, entity2);
        expect(giftCardService.compareGiftCard).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
