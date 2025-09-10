import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { StockMovementFormService, StockMovementFormGroup } from './stock-movement-form.service';
import { IStockMovement } from '../stock-movement.model';
import { StockMovementService } from '../service/stock-movement.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IInventory } from 'app/entities/inventory/inventory.model';
import { InventoryService } from 'app/entities/inventory/service/inventory.service';
import { MovementType } from 'app/entities/enumerations/movement-type.model';

@Component({
  selector: 'sys-stock-movement-update',
  templateUrl: './stock-movement-update.component.html',
})
export class StockMovementUpdateComponent implements OnInit {
  isSaving = false;
  stockMovement: IStockMovement | null = null;
  movementTypeValues = Object.keys(MovementType);

  usersSharedCollection: IUser[] = [];
  inventoriesSharedCollection: IInventory[] = [];

  editForm: StockMovementFormGroup = this.stockMovementFormService.createStockMovementFormGroup();

  constructor(
    protected stockMovementService: StockMovementService,
    protected stockMovementFormService: StockMovementFormService,
    protected userService: UserService,
    protected inventoryService: InventoryService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareInventory = (o1: IInventory | null, o2: IInventory | null): boolean => this.inventoryService.compareInventory(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ stockMovement }) => {
      this.stockMovement = stockMovement;
      if (stockMovement) {
        this.updateForm(stockMovement);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const stockMovement = this.stockMovementFormService.getStockMovement(this.editForm);
    if (stockMovement.id !== null) {
      this.subscribeToSaveResponse(this.stockMovementService.update(stockMovement));
    } else {
      this.subscribeToSaveResponse(this.stockMovementService.create(stockMovement));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IStockMovement>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(stockMovement: IStockMovement): void {
    this.stockMovement = stockMovement;
    this.stockMovementFormService.resetForm(this.editForm, stockMovement);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      stockMovement.createdBy,
      stockMovement.modifiedBy
    );
    this.inventoriesSharedCollection = this.inventoryService.addInventoryToCollectionIfMissing<IInventory>(
      this.inventoriesSharedCollection,
      stockMovement.inventory
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.stockMovement?.createdBy, this.stockMovement?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.inventoryService
      .query()
      .pipe(map((res: HttpResponse<IInventory[]>) => res.body ?? []))
      .pipe(
        map((inventories: IInventory[]) =>
          this.inventoryService.addInventoryToCollectionIfMissing<IInventory>(inventories, this.stockMovement?.inventory)
        )
      )
      .subscribe((inventories: IInventory[]) => (this.inventoriesSharedCollection = inventories));
  }
}
