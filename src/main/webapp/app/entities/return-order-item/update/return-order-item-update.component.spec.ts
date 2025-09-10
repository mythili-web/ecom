import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ReturnOrderItemFormService } from './return-order-item-form.service';
import { ReturnOrderItemService } from '../service/return-order-item.service';
import { IReturnOrderItem } from '../return-order-item.model';
import { IOrderItem } from 'app/entities/order-item/order-item.model';
import { OrderItemService } from 'app/entities/order-item/service/order-item.service';
import { IReturnOrder } from 'app/entities/return-order/return-order.model';
import { ReturnOrderService } from 'app/entities/return-order/service/return-order.service';

import { ReturnOrderItemUpdateComponent } from './return-order-item-update.component';

describe('ReturnOrderItem Management Update Component', () => {
  let comp: ReturnOrderItemUpdateComponent;
  let fixture: ComponentFixture<ReturnOrderItemUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let returnOrderItemFormService: ReturnOrderItemFormService;
  let returnOrderItemService: ReturnOrderItemService;
  let orderItemService: OrderItemService;
  let returnOrderService: ReturnOrderService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ReturnOrderItemUpdateComponent],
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
      .overrideTemplate(ReturnOrderItemUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ReturnOrderItemUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    returnOrderItemFormService = TestBed.inject(ReturnOrderItemFormService);
    returnOrderItemService = TestBed.inject(ReturnOrderItemService);
    orderItemService = TestBed.inject(OrderItemService);
    returnOrderService = TestBed.inject(ReturnOrderService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call OrderItem query and add missing value', () => {
      const returnOrderItem: IReturnOrderItem = { id: 456 };
      const orderItem: IOrderItem = { id: 13949 };
      returnOrderItem.orderItem = orderItem;

      const orderItemCollection: IOrderItem[] = [{ id: 12600 }];
      jest.spyOn(orderItemService, 'query').mockReturnValue(of(new HttpResponse({ body: orderItemCollection })));
      const additionalOrderItems = [orderItem];
      const expectedCollection: IOrderItem[] = [...additionalOrderItems, ...orderItemCollection];
      jest.spyOn(orderItemService, 'addOrderItemToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ returnOrderItem });
      comp.ngOnInit();

      expect(orderItemService.query).toHaveBeenCalled();
      expect(orderItemService.addOrderItemToCollectionIfMissing).toHaveBeenCalledWith(
        orderItemCollection,
        ...additionalOrderItems.map(expect.objectContaining)
      );
      expect(comp.orderItemsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call ReturnOrder query and add missing value', () => {
      const returnOrderItem: IReturnOrderItem = { id: 456 };
      const returnOrder: IReturnOrder = { id: 82917 };
      returnOrderItem.returnOrder = returnOrder;

      const returnOrderCollection: IReturnOrder[] = [{ id: 773 }];
      jest.spyOn(returnOrderService, 'query').mockReturnValue(of(new HttpResponse({ body: returnOrderCollection })));
      const additionalReturnOrders = [returnOrder];
      const expectedCollection: IReturnOrder[] = [...additionalReturnOrders, ...returnOrderCollection];
      jest.spyOn(returnOrderService, 'addReturnOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ returnOrderItem });
      comp.ngOnInit();

      expect(returnOrderService.query).toHaveBeenCalled();
      expect(returnOrderService.addReturnOrderToCollectionIfMissing).toHaveBeenCalledWith(
        returnOrderCollection,
        ...additionalReturnOrders.map(expect.objectContaining)
      );
      expect(comp.returnOrdersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const returnOrderItem: IReturnOrderItem = { id: 456 };
      const orderItem: IOrderItem = { id: 80228 };
      returnOrderItem.orderItem = orderItem;
      const returnOrder: IReturnOrder = { id: 79151 };
      returnOrderItem.returnOrder = returnOrder;

      activatedRoute.data = of({ returnOrderItem });
      comp.ngOnInit();

      expect(comp.orderItemsSharedCollection).toContain(orderItem);
      expect(comp.returnOrdersSharedCollection).toContain(returnOrder);
      expect(comp.returnOrderItem).toEqual(returnOrderItem);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReturnOrderItem>>();
      const returnOrderItem = { id: 123 };
      jest.spyOn(returnOrderItemFormService, 'getReturnOrderItem').mockReturnValue(returnOrderItem);
      jest.spyOn(returnOrderItemService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ returnOrderItem });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: returnOrderItem }));
      saveSubject.complete();

      // THEN
      expect(returnOrderItemFormService.getReturnOrderItem).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(returnOrderItemService.update).toHaveBeenCalledWith(expect.objectContaining(returnOrderItem));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReturnOrderItem>>();
      const returnOrderItem = { id: 123 };
      jest.spyOn(returnOrderItemFormService, 'getReturnOrderItem').mockReturnValue({ id: null });
      jest.spyOn(returnOrderItemService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ returnOrderItem: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: returnOrderItem }));
      saveSubject.complete();

      // THEN
      expect(returnOrderItemFormService.getReturnOrderItem).toHaveBeenCalled();
      expect(returnOrderItemService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReturnOrderItem>>();
      const returnOrderItem = { id: 123 };
      jest.spyOn(returnOrderItemService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ returnOrderItem });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(returnOrderItemService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareOrderItem', () => {
      it('Should forward to orderItemService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderItemService, 'compareOrderItem');
        comp.compareOrderItem(entity, entity2);
        expect(orderItemService.compareOrderItem).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareReturnOrder', () => {
      it('Should forward to returnOrderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(returnOrderService, 'compareReturnOrder');
        comp.compareReturnOrder(entity, entity2);
        expect(returnOrderService.compareReturnOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
