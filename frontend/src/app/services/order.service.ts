import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Globals } from '../global/globals';
import { map, Observable } from 'rxjs';
import { CheckoutDto } from '../dtos/checkout';
import { ReservationInfoDto } from '../dtos/reservation';

@Injectable({
  providedIn: 'root',
})
export class OrderService {
  private readonly orderBaseUri: string = this.globals.backendUri + '/order';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  /**
   * Performs a checkout for an entire reservation group.
   * Sends the provided checkout data to the backend and creates a new order.
   *
   * @param data The checkout information, including user, address, and reservation group.
   * @returns An observable containing the created order information (as CheckoutDto).
   */
  createCheckoutFromReservation(data: CheckoutDto): Observable<number> {
    return this.http.post<number>(`${this.orderBaseUri}/createCheckout`, data);
  }

  /**
   * Retrieves the prices for all seats in the given reservation group.
   * Calls the backend API and returns a mapping from seat IDs to prices.
   *
   * @param data The reservation group data, including seats and performance.
   * @returns An observable of a Map mapping seat IDs to their prices.
   */
  getPriceForSeats(data: ReservationInfoDto): Observable<Map<number, number>> {
    return this.http
      .post<{ [seatId: number]: number }>(`${this.orderBaseUri}/getPriceForSeats`, data)
      .pipe(map(obj => new Map<number, number>(Object.entries(obj).map(([k, v]) => [Number(k), v as number]))));
  }

  /**
   * Performs a checkout for a single ticket (seat) within a reservation group.
   * Sends the checkout data to the backend and creates an order for a single ticket only.
   *
   * @param data The checkout information, including user, address, reservation group, and single seat ID.
   * @returns An observable containing the created order information (as CheckoutDto).
   */
  createCheckoutFromSingleReservation(data: CheckoutDto): Observable<number> {
    return this.http.post<number>(`${this.orderBaseUri}/createCheckoutSingleTicket`, data);
  }

  cancelOrder(id: number) {
    return this.http.delete(`${this.orderBaseUri}/${id}`, {
      responseType: 'blob' as const,
    });
  }
}
