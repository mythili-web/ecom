import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { SignInComponent } from './sign-in.component';
import { SignUpComponent } from './sign-up.component';
import { AuthRoutingModule } from './auth-routing.module';

@NgModule({
  declarations: [SignInComponent, SignUpComponent],
  imports: [CommonModule, ReactiveFormsModule, AuthRoutingModule],
  exports: [SignInComponent, SignUpComponent],
})
export class AuthModule {}
