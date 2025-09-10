import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IKnowledgeBase } from '../knowledge-base.model';

@Component({
  selector: 'sys-knowledge-base-detail',
  templateUrl: './knowledge-base-detail.component.html',
})
export class KnowledgeBaseDetailComponent implements OnInit {
  knowledgeBase: IKnowledgeBase | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ knowledgeBase }) => {
      this.knowledgeBase = knowledgeBase;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
