import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IProductMedia } from '../product-media.model';

@Component({
  selector: 'sys-product-media-detail',
  templateUrl: './product-media-detail.component.html',
})
export class ProductMediaDetailComponent implements OnInit {
  productMedia: IProductMedia | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productMedia }) => {
      this.productMedia = productMedia;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
