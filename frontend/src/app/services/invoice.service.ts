import { Injectable } from '@angular/core';
import { Globals } from '../global/globals';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class InvoiceService {
  private invoiceBaseUri: string = this.globals.backendUri + '/invoice';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  getInvoice(orderId: number) {
    this.http
      .get(`${this.invoiceBaseUri}/${orderId}`, {
        responseType: 'blob' as const,
      })
      .subscribe({
        next: data => {
          const url = window.URL.createObjectURL(data);
          const a = document.createElement('a');
          a.href = url;
          a.download = 'invoice.pdf';
          a.click();
          window.URL.revokeObjectURL(url);
        },
        error: err => {
          console.log(err);
        },
      });
  }

  getCancelledInvoice(orderId: number) {
    this.http
      .get(`${this.invoiceBaseUri}/${orderId}/cancelled`, {
        responseType: 'blob' as const,
      })
      .subscribe({
        next: data => {
          const url = window.URL.createObjectURL(data);
          const a = document.createElement('a');
          a.href = url;
          a.download = 'cancellationInvoice.pdf';
          a.click();
          window.URL.revokeObjectURL(url);
        },
        error: err => {
          console.log(err);
        },
      });
  }
}
