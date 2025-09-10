import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IShipmentTracking } from '../shipment-tracking.model';

@Component({
  selector: 'sys-shipment-tracking-detail',
  templateUrl: './shipment-tracking-detail.component.html',
})
export class ShipmentTrackingDetailComponent implements OnInit {
  shipmentTracking: IShipmentTracking | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ shipmentTracking }) => {
      this.shipmentTracking = shipmentTracking;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
