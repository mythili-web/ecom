import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { AuthenticationLogComponent } from './list/authentication-log.component';
import { AuthenticationLogDetailComponent } from './detail/authentication-log-detail.component';
import { AuthenticationLogUpdateComponent } from './update/authentication-log-update.component';
import { AuthenticationLogDeleteDialogComponent } from './delete/authentication-log-delete-dialog.component';
import { AuthenticationLogRoutingModule } from './route/authentication-log-routing.module';

@NgModule({
  imports: [SharedModule, AuthenticationLogRoutingModule],
  declarations: [
    AuthenticationLogComponent,
    AuthenticationLogDetailComponent,
    AuthenticationLogUpdateComponent,
    AuthenticationLogDeleteDialogComponent,
  ],
})
export class AuthenticationLogModule {}
