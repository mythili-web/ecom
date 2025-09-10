import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ISecurityLevel } from '../security-level.model';

@Component({
  selector: 'sys-security-level-detail',
  templateUrl: './security-level-detail.component.html',
})
export class SecurityLevelDetailComponent implements OnInit {
  securityLevel: ISecurityLevel | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ securityLevel }) => {
      this.securityLevel = securityLevel;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
