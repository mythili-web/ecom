import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { PincodeFormService, PincodeFormGroup } from './pincode-form.service';
import { IPincode } from '../pincode.model';
import { PincodeService } from '../service/pincode.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { ServiceQuality } from 'app/entities/enumerations/service-quality.model';

@Component({
  selector: 'sys-pincode-update',
  templateUrl: './pincode-update.component.html',
})
export class PincodeUpdateComponent implements OnInit {
  isSaving = false;
  pincode: IPincode | null = null;
  serviceQualityValues = Object.keys(ServiceQuality);

  usersSharedCollection: IUser[] = [];
  citiesSharedCollection: ICity[] = [];

  editForm: PincodeFormGroup = this.pincodeFormService.createPincodeFormGroup();

  constructor(
    protected pincodeService: PincodeService,
    protected pincodeFormService: PincodeFormService,
    protected userService: UserService,
    protected cityService: CityService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ pincode }) => {
      this.pincode = pincode;
      if (pincode) {
        this.updateForm(pincode);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const pincode = this.pincodeFormService.getPincode(this.editForm);
    if (pincode.id !== null) {
      this.subscribeToSaveResponse(this.pincodeService.update(pincode));
    } else {
      this.subscribeToSaveResponse(this.pincodeService.create(pincode));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IPincode>>): void {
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

  protected updateForm(pincode: IPincode): void {
    this.pincode = pincode;
    this.pincodeFormService.resetForm(this.editForm, pincode);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      pincode.createdBy,
      pincode.modifiedBy
    );
    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(this.citiesSharedCollection, pincode.city);
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.pincode?.createdBy, this.pincode?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.pincode?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));
  }
}
