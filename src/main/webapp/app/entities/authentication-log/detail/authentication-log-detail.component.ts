import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IAuthenticationLog } from '../authentication-log.model';

@Component({
  selector: 'sys-authentication-log-detail',
  templateUrl: './authentication-log-detail.component.html',
})
export class AuthenticationLogDetailComponent implements OnInit {
  authenticationLog: IAuthenticationLog | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ authenticationLog }) => {
      this.authenticationLog = authenticationLog;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
