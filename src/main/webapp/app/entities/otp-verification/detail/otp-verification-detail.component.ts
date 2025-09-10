import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IOtpVerification } from '../otp-verification.model';

@Component({
  selector: 'sys-otp-verification-detail',
  templateUrl: './otp-verification-detail.component.html',
})
export class OtpVerificationDetailComponent implements OnInit {
  otpVerification: IOtpVerification | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ otpVerification }) => {
      this.otpVerification = otpVerification;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
