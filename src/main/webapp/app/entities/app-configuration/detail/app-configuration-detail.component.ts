import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IAppConfiguration } from '../app-configuration.model';
import { DataUtils } from 'app/core/util/data-util.service';

@Component({
  selector: 'sys-app-configuration-detail',
  templateUrl: './app-configuration-detail.component.html',
})
export class AppConfigurationDetailComponent implements OnInit {
  appConfiguration: IAppConfiguration | null = null;

  constructor(protected dataUtils: DataUtils, protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ appConfiguration }) => {
      this.appConfiguration = appConfiguration;
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  previousState(): void {
    window.history.back();
  }
}
