import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IResponseTemplate } from '../response-template.model';

@Component({
  selector: 'sys-response-template-detail',
  templateUrl: './response-template-detail.component.html',
})
export class ResponseTemplateDetailComponent implements OnInit {
  responseTemplate: IResponseTemplate | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ responseTemplate }) => {
      this.responseTemplate = responseTemplate;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
