import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IRegionalInventory } from '../regional-inventory.model';

@Component({
  selector: 'sys-regional-inventory-detail',
  templateUrl: './regional-inventory-detail.component.html',
})
export class RegionalInventoryDetailComponent implements OnInit {
  regionalInventory: IRegionalInventory | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ regionalInventory }) => {
      this.regionalInventory = regionalInventory;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
