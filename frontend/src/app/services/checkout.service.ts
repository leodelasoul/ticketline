import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Globals } from '../global/globals';
import { map, Observable } from 'rxjs';
import { CheckoutDto, CheckoutExistingDataDto } from '../dtos/checkout';
import { ReservationGroupDto } from '../dtos/reservation';

@Injectable({
  providedIn: 'root',
})
export class CheckoutService {
  private readonly checkoutBaseUri: string = this.globals.backendUri + '/checkout';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  createCheckout(data: CheckoutDto): Observable<CheckoutDto> {
    return this.http.post<CheckoutDto>(`${this.checkoutBaseUri}`, data);
  }

  getPriceForSeats(data: ReservationGroupDto): Observable<Map<number, number>> {
    return this.http
      .post<{ [seatId: number]: number }>(`${this.checkoutBaseUri}/getPriceForSeats`, data)
      .pipe(map(obj => new Map<number, number>(Object.entries(obj).map(([k, v]) => [Number(k), v as number]))));
  }
}
