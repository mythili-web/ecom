import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IProductMediaVariant } from '../product-media-variant.model';

@Component({
  selector: 'sys-product-media-variant-detail',
  templateUrl: './product-media-variant-detail.component.html',
})
export class ProductMediaVariantDetailComponent implements OnInit {
  productMediaVariant: IProductMediaVariant | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productMediaVariant }) => {
      this.productMediaVariant = productMediaVariant;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
