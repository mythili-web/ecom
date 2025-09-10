import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IProductAvailability } from '../product-availability.model';

@Component({
  selector: 'sys-product-availability-detail',
  templateUrl: './product-availability-detail.component.html',
})
export class ProductAvailabilityDetailComponent implements OnInit {
  productAvailability: IProductAvailability | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productAvailability }) => {
      this.productAvailability = productAvailability;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
