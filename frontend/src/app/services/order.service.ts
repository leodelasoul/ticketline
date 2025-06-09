import { Injectable } from '@angular/core';
import { Globals } from '../global/globals';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class OrderService {
  private orderBaseUri: string = this.globals.backendUri + '/order';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  cancelOrder(id: number) {
    return this.http.delete(`${this.orderBaseUri}/${id}/cancel`, {
      responseType: 'blob' as const,
    });
  }
}
