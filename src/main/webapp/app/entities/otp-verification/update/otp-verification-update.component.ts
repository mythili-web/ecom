import { Component } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { ICountry } from 'app/entities/country/country.model';
import { OtpVerificationFormService } from './otp-verification-form.service';

@Component({
  selector: 'sys-otp-verification-update',
  templateUrl: './otp-verification-update.component.html',
})
export class OtpVerificationUpdateComponent {
  usersSharedCollection: IUser[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];
  countriesSharedCollection: ICountry[] = [];
  otpTypeValues: string[] = [];
  otpPurposeValues: string[] = [];
  editForm: FormGroup;
  isSaving = false;

  constructor(private otpVerificationFormService: OtpVerificationFormService) {
    this.editForm = this.otpVerificationFormService.createOtpVerificationFormGroup();
  }

  compareUser(o1: IUser | null, o2: IUser | null): boolean {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  compareUserProfile(o1: IUserProfile | null, o2: IUserProfile | null): boolean {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  compareCountry(o1: ICountry | null, o2: ICountry | null): boolean {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    // Implement save logic here
    this.isSaving = true;
    // ...save logic...
    this.isSaving = false;
  }

  verifyOtp(): void {
    // Implement OTP verification logic here
    console.log('verifyOtp called');
  }
}
