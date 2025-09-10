import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { StockMovementFormService } from './stock-movement-form.service';
import { StockMovementService } from '../service/stock-movement.service';
import { IStockMovement } from '../stock-movement.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IInventory } from 'app/entities/inventory/inventory.model';
import { InventoryService } from 'app/entities/inventory/service/inventory.service';

import { StockMovementUpdateComponent } from './stock-movement-update.component';

describe('StockMovement Management Update Component', () => {
  let comp: StockMovementUpdateComponent;
  let fixture: ComponentFixture<StockMovementUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let stockMovementFormService: StockMovementFormService;
  let stockMovementService: StockMovementService;
  let userService: UserService;
  let inventoryService: InventoryService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [StockMovementUpdateComponent],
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
      .overrideTemplate(StockMovementUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(StockMovementUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    stockMovementFormService = TestBed.inject(StockMovementFormService);
    stockMovementService = TestBed.inject(StockMovementService);
    userService = TestBed.inject(UserService);
    inventoryService = TestBed.inject(InventoryService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const stockMovement: IStockMovement = { id: 456 };
      const createdBy: IUser = { id: 21365 };
      stockMovement.createdBy = createdBy;
      const modifiedBy: IUser = { id: 45534 };
      stockMovement.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 76253 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ stockMovement });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Inventory query and add missing value', () => {
      const stockMovement: IStockMovement = { id: 456 };
      const inventory: IInventory = { id: 88293 };
      stockMovement.inventory = inventory;

      const inventoryCollection: IInventory[] = [{ id: 92444 }];
      jest.spyOn(inventoryService, 'query').mockReturnValue(of(new HttpResponse({ body: inventoryCollection })));
      const additionalInventories = [inventory];
      const expectedCollection: IInventory[] = [...additionalInventories, ...inventoryCollection];
      jest.spyOn(inventoryService, 'addInventoryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ stockMovement });
      comp.ngOnInit();

      expect(inventoryService.query).toHaveBeenCalled();
      expect(inventoryService.addInventoryToCollectionIfMissing).toHaveBeenCalledWith(
        inventoryCollection,
        ...additionalInventories.map(expect.objectContaining)
      );
      expect(comp.inventoriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const stockMovement: IStockMovement = { id: 456 };
      const createdBy: IUser = { id: 24397 };
      stockMovement.createdBy = createdBy;
      const modifiedBy: IUser = { id: 27679 };
      stockMovement.modifiedBy = modifiedBy;
      const inventory: IInventory = { id: 56476 };
      stockMovement.inventory = inventory;

      activatedRoute.data = of({ stockMovement });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.inventoriesSharedCollection).toContain(inventory);
      expect(comp.stockMovement).toEqual(stockMovement);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IStockMovement>>();
      const stockMovement = { id: 123 };
      jest.spyOn(stockMovementFormService, 'getStockMovement').mockReturnValue(stockMovement);
      jest.spyOn(stockMovementService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ stockMovement });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: stockMovement }));
      saveSubject.complete();

      // THEN
      expect(stockMovementFormService.getStockMovement).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(stockMovementService.update).toHaveBeenCalledWith(expect.objectContaining(stockMovement));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IStockMovement>>();
      const stockMovement = { id: 123 };
      jest.spyOn(stockMovementFormService, 'getStockMovement').mockReturnValue({ id: null });
      jest.spyOn(stockMovementService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ stockMovement: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: stockMovement }));
      saveSubject.complete();

      // THEN
      expect(stockMovementFormService.getStockMovement).toHaveBeenCalled();
      expect(stockMovementService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IStockMovement>>();
      const stockMovement = { id: 123 };
      jest.spyOn(stockMovementService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ stockMovement });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(stockMovementService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('Should forward to userService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareInventory', () => {
      it('Should forward to inventoryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(inventoryService, 'compareInventory');
        comp.compareInventory(entity, entity2);
        expect(inventoryService.compareInventory).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
