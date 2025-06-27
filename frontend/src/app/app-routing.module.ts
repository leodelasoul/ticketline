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
import { VenueComponent } from './components/venue/venue.component';
import { CreateNewsComponent } from './components/news/create/create-news.component';
import { EventComponent } from './components/event/event.component';
import { VenueEditComponent } from './components/venue/venue-edit/venue-edit.component';
import { EventDetailViewComponent } from './components/event/event-detail-view/event-detail-view.component';
import { OrderComponent } from './components/order/order.component';
import { CheckoutComponent } from './components/checkout/checkout.component';
import { SeatingPlanComponent } from './components/stage/seating-plan/seating-plan.component';
import { EventCreateComponent } from './components/event/event-create/event-create.component';
import { EditorComponent } from './components/stage/editor/editor.component';
import { VenueCreateComponent } from './components/venue/venue-create/venue-create.component';
import { VenueStageConfirmComponent } from './components/venue-stage/confirm/confirm.component';
import { WorkflowStartComponent } from './components/venue-stage/workflow-start/workflow-start.component';

const routes: Routes = [
  { path: '', canActivate: mapToCanActivate([AuthGuard]), component: HomeComponent },
  { path: 'login', component: LoginComponent, canActivate: [PreventLoginAccessGuard] },
  { path: 'news', canActivate: mapToCanActivate([AuthGuard]), component: NewsComponent },
  { path: 'news/create', canActivate: mapToCanActivate([AdminGuard]), component: CreateNewsComponent },
  { path: 'event', canActivate: mapToCanActivate([AuthGuard]), component: EventComponent },
  { path: 'event/create', canActivate: mapToCanActivate([AuthGuard]), component: EventCreateComponent },
  { path: 'order', canActivate: mapToCanActivate([AuthGuard]), component: OrderComponent },
  { path: 'checkout', canActivate: mapToCanActivate([AuthGuard]), component: CheckoutComponent },
  { path: 'event/:id', canActivate: mapToCanActivate([AuthGuard]), component: EventDetailViewComponent },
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
        path: 'edit/:id',
        canActivate: mapToCanActivate([AdminGuard]),
        component: UserCreateEditComponent,
        data: { mode: UserCreateEditMode.EDIT },
      },
      {
        path: 'details/:id',
        canActivate: mapToCanActivate([AdminGuard]),
        component: UserCreateEditComponent,
        data: { mode: UserCreateEditMode.DETAIL },
      },
    ],
  },
  { path: 'register', component: UserCreateEditComponent, data: { mode: UserCreateEditMode.REGISTER } },
  { path: 'verification-success', component: VerificationSuccessComponent },
  { path: 'forgot-password', component: ResetPasswordComponent, data: { mode: ResetPasswordMode.FORGOT } },
  {
    path: 'venue',
    component: VenueComponent,
    canActivate: mapToCanActivate([AdminGuard]),
  },
  {
    path: 'venue/edit/:id',
    component: VenueEditComponent,
    canActivate: [AuthGuard, AdminGuard],
  },
  // id has to be performanceID
  { path: 'performance/:id/stage', component: SeatingPlanComponent },

  {
    path: 'stage/create',
    component: EditorComponent,
    canActivate: mapToCanActivate([AdminGuard]),
  },
  {
    path: 'stage/:stageId/edit',
    component: EditorComponent,
    canActivate: mapToCanActivate([AdminGuard]),
  },
  {
    path: 'venue/create',
    canActivate: mapToCanActivate([AdminGuard]),
    component: VenueCreateComponent,
  },
  {
    path: 'venue-stage/confirm',
    canActivate: mapToCanActivate([AdminGuard]),
    component: VenueStageConfirmComponent,
  },
  {
    path: 'venue-stage/create',
    component: WorkflowStartComponent,
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
