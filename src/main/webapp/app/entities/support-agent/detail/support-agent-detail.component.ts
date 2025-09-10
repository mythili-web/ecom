import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ISupportAgent } from '../support-agent.model';

@Component({
  selector: 'sys-support-agent-detail',
  templateUrl: './support-agent-detail.component.html',
})
export class SupportAgentDetailComponent implements OnInit {
  supportAgent: ISupportAgent | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ supportAgent }) => {
      this.supportAgent = supportAgent;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
