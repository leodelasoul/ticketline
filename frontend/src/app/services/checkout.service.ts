import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Globals } from '../global/globals';
import { Observable } from 'rxjs';
import { CheckoutExistingDataDto } from '../dtos/checkout';

@Injectable({
  providedIn: 'root',
})
export class CheckoutService {
  private readonly checkoutBaseUri: string = this.globals.backendUri + '/checkout';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  /**
   * Loads existing checkout data for the currently logged-in user
   */
  getExistingCheckoutData(email: string): Observable<CheckoutExistingDataDto> {
    const params = new HttpParams().set('email', email);
    return this.http.get<CheckoutExistingDataDto>(this.checkoutBaseUri, { params });
  }
}
