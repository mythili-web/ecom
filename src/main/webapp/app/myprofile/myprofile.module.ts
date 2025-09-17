import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { ReactiveFormsModule } from '@angular/forms';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { MyprofileComponent } from './myprofile.component';
import { MyprofileRoutingModule } from './myprofile-routing.module';

@NgModule({
  declarations: [MyprofileComponent],
  imports: [CommonModule, HttpClientModule, ReactiveFormsModule, FontAwesomeModule, MyprofileRoutingModule],
})
export class MyprofileModule {}
