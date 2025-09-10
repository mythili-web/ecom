import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ISupportTeam } from '../support-team.model';

@Component({
  selector: 'sys-support-team-detail',
  templateUrl: './support-team-detail.component.html',
})
export class SupportTeamDetailComponent implements OnInit {
  supportTeam: ISupportTeam | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ supportTeam }) => {
      this.supportTeam = supportTeam;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
