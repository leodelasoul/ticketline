import { BrowserModule } from '@angular/platform-browser';
import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { HeaderComponent } from './components/header/header.component';
import { FooterComponent } from './components/footer/footer.component';
import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/login/login.component';
import { NgbModule, NgbPaginationModule } from '@ng-bootstrap/ng-bootstrap';
import { httpInterceptorProviders } from './interceptors';
import { NewsComponent } from './components/news/news.component';
import { ToastrModule } from 'ngx-toastr';
import { CommonModule, DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink, RouterModule } from '@angular/router';
import { UserCreateEditComponent } from './components/user/user-create-edit/user-create-edit.component';
import { VerificationSuccessComponent } from './components/verification-success/verification-success.component';
import { NewsDetailComponent } from './components/news/news-detail/news-detail.component';
import { CreateNewsComponent } from './components/news/create/create-news.component';
import { VenueComponent } from './components/venue/venue.component';
import { ConfirmDeleteDialogComponent } from './components/confirm-delete-dialog/confirm-delete-dialog.component';
import { UserComponent } from './components/user/user.component';
import { EventComponent } from './components/event/event.component';
import { BaseChartDirective, provideCharts, withDefaultRegisterables } from 'ng2-charts';
import { EventAutocompleteComponent } from './components/autocomplete/event/event.autocomplete.component';
import { VenueEditComponent } from './components/venue/venue-edit/venue-edit.component';
import { AdminNewsComponent } from './components/news/admin-news/admin-news.component';
import { PaginationComponent } from './components/shared/pagination/pagination.component';
import { OrderComponent } from './components/order/order.component';
import { SeenNewsComponent } from './components/news/seen-news/seen-news.component';
import { EventCreateComponent } from './components/event/event-create/event-create.component';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { NgxSliderModule } from '@angular-slider/ngx-slider';
import { ResetPasswordComponent } from './components/reset-password/reset-password.component';
import { VenueCreateComponent } from './components/venue/venue-create/venue-create.component';

@NgModule({
  declarations: [
    AppComponent,
    HeaderComponent,
    FooterComponent,
    HomeComponent,
    LoginComponent,
    NewsComponent,
    UserCreateEditComponent,
    VerificationSuccessComponent,
    CreateNewsComponent,
    NewsDetailComponent,
    VenueComponent,
    ConfirmDeleteDialogComponent,
    UserComponent,
    EventComponent,
    VenueEditComponent,
    EventAutocompleteComponent,
    AdminNewsComponent,
    OrderComponent,
    SeenNewsComponent,
    EventCreateComponent,
    ResetPasswordComponent,
    VenueCreateComponent,
  ],

  bootstrap: [AppComponent],
  imports: [
    BrowserModule,
    FormsModule,
    BrowserAnimationsModule,
    CommonModule,
    AppRoutingModule,
    ReactiveFormsModule,
    NgbModule,
    NgbPaginationModule,
    RouterLink,
    DecimalPipe,
    ToastrModule.forRoot({
      positionClass: 'toast-top-right',
      preventDuplicates: true,
      timeOut: 3000,
      toastClass: 'ngx-toastr custom-toast',
      enableHtml: true,
    }),
    RouterModule,
    BaseChartDirective,
    PaginationComponent,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatChipsModule,
    MatButtonModule,
    NgxSliderModule,
  ],
  providers: [
    DatePipe,
    httpInterceptorProviders,
    provideHttpClient(withInterceptorsFromDi()),
    provideCharts(withDefaultRegisterables()),
  ],
  exports: [ConfirmDeleteDialogComponent, EventAutocompleteComponent],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class AppModule {}
