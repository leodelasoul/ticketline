import { Injectable } from '@angular/core';
import { Globals } from '../global/globals';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class TicketService {
  private ticketBaseUri: string = this.globals.backendUri + '/ticket';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  getSingleTicket(reservationId: number) {
    this.http
      .get(`${this.ticketBaseUri}/${reservationId}`, {
        responseType: 'blob' as const,
      })
      .subscribe({
        next: data => {
          const url = window.URL.createObjectURL(data);
          const a = document.createElement('a');
          a.href = url;
          a.download = 'SingleTicket.pdf';
          a.click();
          window.URL.revokeObjectURL(url);
        },
        error: err => {
          console.log(err);
        },
      });
  }

  getAllTickets(orderId: number) {
    this.http
      .get(`${this.ticketBaseUri}/order/${orderId}`, {
        responseType: 'blob' as const,
      })
      .subscribe({
        next: data => {
          const url = window.URL.createObjectURL(data);
          const a = document.createElement('a');
          a.href = url;
          a.download = 'OrderTickets.pdf';
          a.click();
          window.URL.revokeObjectURL(url);
        },
        error: err => {
          console.log(err);
        },
      });
  }
}
