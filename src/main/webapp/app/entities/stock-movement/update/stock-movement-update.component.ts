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
import { IRegionalInventory } from 'app/entities/regional-inventory/regional-inventory.model';
import { RegionalInventoryService } from 'app/entities/regional-inventory/service/regional-inventory.service';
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
  regionalInventoriesSharedCollection: IRegionalInventory[] = [];

  editForm: StockMovementFormGroup = this.stockMovementFormService.createStockMovementFormGroup();

  constructor(
    protected stockMovementService: StockMovementService,
    protected stockMovementFormService: StockMovementFormService,
    protected userService: UserService,
    protected regionalInventoryService: RegionalInventoryService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareRegionalInventory = (o1: IRegionalInventory | null, o2: IRegionalInventory | null): boolean =>
    this.regionalInventoryService.compareRegionalInventory(o1, o2);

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
    this.regionalInventoriesSharedCollection = this.regionalInventoryService.addRegionalInventoryToCollectionIfMissing<IRegionalInventory>(
      this.regionalInventoriesSharedCollection,
      stockMovement.regionalInventory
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

    this.regionalInventoryService
      .query()
      .pipe(map((res: HttpResponse<IRegionalInventory[]>) => res.body ?? []))
      .pipe(
        map((regionalInventories: IRegionalInventory[]) =>
          this.regionalInventoryService.addRegionalInventoryToCollectionIfMissing<IRegionalInventory>(
            regionalInventories,
            this.stockMovement?.regionalInventory
          )
        )
      )
      .subscribe((regionalInventories: IRegionalInventory[]) => (this.regionalInventoriesSharedCollection = regionalInventories));
  }
}
