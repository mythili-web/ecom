import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SharedModule } from 'app/shared/shared.module';
import { HOME_ROUTE } from './home.route';
import { HomeComponent } from './home.component';
import { CountryService } from './country.service';
import { SessionStorageService } from 'ngx-webstorage';

@NgModule({
  imports: [SharedModule, RouterModule.forChild([HOME_ROUTE]), FormsModule],
  declarations: [HomeComponent],
  providers: [CountryService, SessionStorageService],
})
export class HomeModule {}
