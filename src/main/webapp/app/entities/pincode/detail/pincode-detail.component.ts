import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IPincode } from '../pincode.model';

@Component({
  selector: 'sys-pincode-detail',
  templateUrl: './pincode-detail.component.html',
})
export class PincodeDetailComponent implements OnInit {
  pincode: IPincode | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ pincode }) => {
      this.pincode = pincode;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
