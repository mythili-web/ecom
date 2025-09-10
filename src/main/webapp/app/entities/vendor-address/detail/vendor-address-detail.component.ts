import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IVendorAddress } from '../vendor-address.model';

@Component({
  selector: 'sys-vendor-address-detail',
  templateUrl: './vendor-address-detail.component.html',
})
export class VendorAddressDetailComponent implements OnInit {
  vendorAddress: IVendorAddress | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ vendorAddress }) => {
      this.vendorAddress = vendorAddress;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
