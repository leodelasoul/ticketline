import { NgModule } from '@angular/core';
import { mapToCanActivate, RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/login/login.component';
import { AuthGuard } from './guards/auth.guard';
import { NewsComponent } from './components/news/news.component';
import { PreventLoginAccessGuard } from './guards/prevent-login-access.guard';
import { UserComponent } from './components/user/user.component';
import { AdminGuard } from './guards/admin.guard';
import { UserCreateEditMode } from './enums/user.enum';
import { UserCreateEditComponent } from './components/user/user-create-edit/user-create-edit.component';
import { VerificationSuccessComponent } from './components/verification-success/verification-success.component';
import { ResetPasswordComponent } from './components/reset-password/reset-password.component';
import { ResetPasswordMode } from './enums/reset-pw.enum';
import { EventComponent } from './components/event/event.component';

const routes: Routes = [
  { path: '', canActivate: mapToCanActivate([AuthGuard]), component: HomeComponent },
  { path: 'login', component: LoginComponent, canActivate: [PreventLoginAccessGuard] },
  { path: 'news', canActivate: mapToCanActivate([AuthGuard]), component: NewsComponent },
  { path: 'event', canActivate: mapToCanActivate([AuthGuard]), component: EventComponent },
  {
    path: 'user',
    children: [
      {
        path: '',
        canActivate: mapToCanActivate([AdminGuard]),
        component: UserComponent,
      },
      {
        path: 'create',
        canActivate: mapToCanActivate([AdminGuard]),
        component: UserCreateEditComponent,
        data: { mode: UserCreateEditMode.CREATE },
      },
      {
        path: 'edit',
        canActivate: mapToCanActivate([AuthGuard]),
        component: UserCreateEditComponent,
        data: { mode: UserCreateEditMode.EDIT },
      },
      {
        path: 'edit/:email',
        canActivate: mapToCanActivate([AdminGuard]),
        component: UserCreateEditComponent,
        data: { mode: UserCreateEditMode.EDIT },
      },
    ],
  },
  { path: 'register', component: UserCreateEditComponent, data: { mode: UserCreateEditMode.REGISTER } },
  { path: 'verification-success', component: VerificationSuccessComponent },
  { path: 'forgot-password', component: ResetPasswordComponent, data: { mode: ResetPasswordMode.FORGOT } },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
