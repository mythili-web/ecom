import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { PaymentGatewayFormService, PaymentGatewayFormGroup } from './payment-gateway-form.service';
import { IPaymentGateway } from '../payment-gateway.model';
import { PaymentGatewayService } from '../service/payment-gateway.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';

@Component({
  selector: 'sys-payment-gateway-update',
  templateUrl: './payment-gateway-update.component.html',
})
export class PaymentGatewayUpdateComponent implements OnInit {
  isSaving = false;
  paymentGateway: IPaymentGateway | null = null;

  usersSharedCollection: IUser[] = [];
  countriesSharedCollection: ICountry[] = [];

  editForm: PaymentGatewayFormGroup = this.paymentGatewayFormService.createPaymentGatewayFormGroup();

  constructor(
    protected paymentGatewayService: PaymentGatewayService,
    protected paymentGatewayFormService: PaymentGatewayFormService,
    protected userService: UserService,
    protected countryService: CountryService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ paymentGateway }) => {
      this.paymentGateway = paymentGateway;
      if (paymentGateway) {
        this.updateForm(paymentGateway);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const paymentGateway = this.paymentGatewayFormService.getPaymentGateway(this.editForm);
    if (paymentGateway.id !== null) {
      this.subscribeToSaveResponse(this.paymentGatewayService.update(paymentGateway));
    } else {
      this.subscribeToSaveResponse(this.paymentGatewayService.create(paymentGateway));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IPaymentGateway>>): void {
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

  protected updateForm(paymentGateway: IPaymentGateway): void {
    this.paymentGateway = paymentGateway;
    this.paymentGatewayFormService.resetForm(this.editForm, paymentGateway);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      paymentGateway.createdBy,
      paymentGateway.modifiedBy
    );
    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      paymentGateway.country
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.paymentGateway?.createdBy, this.paymentGateway?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.paymentGateway?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));
  }
}
