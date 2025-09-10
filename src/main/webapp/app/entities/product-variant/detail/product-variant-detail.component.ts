import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IProductVariant } from '../product-variant.model';

@Component({
  selector: 'sys-product-variant-detail',
  templateUrl: './product-variant-detail.component.html',
})
export class ProductVariantDetailComponent implements OnInit {
  productVariant: IProductVariant | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productVariant }) => {
      this.productVariant = productVariant;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
