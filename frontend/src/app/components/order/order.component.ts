import { Component, OnInit } from '@angular/core';
import { ReservationGroupDto, ReservationInfoDto } from '../../dtos/reservation';
import { AuthService } from '../../services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { ErrorFormatterService } from '../../services/error-formatter.service';
import { ReservationService } from '../../services/reservation.service';
import { PaginatedResponse, Pagination } from '../../dtos/pagination';
import { EventTypeEnum } from '../../enums/event-type.enum';
import { EventService } from '../../services/event.service';
import { TicketService } from '../../services/ticket.service';
import { InvoiceService } from '../../services/invoice.service';
import { OrderService } from '../../services/order.service';
import { Router } from '@angular/router';
import { SeatWithReservationIdDto } from '../../dtos/seat';

@Component({
  selector: 'app-order',
  templateUrl: './order.component.html',
  styleUrl: './order.component.scss',
  standalone: false,
})
export class OrderComponent implements OnInit {
  reservationGroups: ReservationGroupDto[];

  selectedReservationGroup: ReservationGroupDto = null;

  pagination: Pagination = {
    page: 1,
    size: 10,
    totalItems: 0,
    totalPages: 0,
  };

  imageUrls: Map<number, string> = new Map();

  fallbackImages: Map<EventTypeEnum, string> = new Map<EventTypeEnum, string>([
    [EventTypeEnum.CONCERT, '/assets/fallbacks/concert-thumbnail.webp'],
    [EventTypeEnum.MOVIE, '/assets/fallbacks/movie-thumbnail.webp'],
    [EventTypeEnum.THEATER, '/assets/fallbacks/theater-thumbnail.webp'],
    [EventTypeEnum.KEYNOTE, '/assets/fallbacks/keynote-thumbnail.webp'],
  ]);

  constructor(
    private reservationService: ReservationService,
    private eventService: EventService,
    private ticketService: TicketService,
    private invoiceService: InvoiceService,
    private orderService: OrderService,
    private authService: AuthService,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService,
    private router: Router
  ) {}

  ngOnInit(): void {
    console.log('Order load');
    this.loadReservationGroups(this.pagination.page);
  }

  loadReservationGroups(page: number) {
    this.reservationService.getUserOrders(page - 1, this.pagination.size).subscribe({
      next: (response: PaginatedResponse<ReservationGroupDto>) => {
        this.reservationGroups = response.content;
        this.pagination = {
          page: response.pageable.pageNumber + 1,
          size: response.pageable.pageSize,
          totalItems: response.totalElements,
          totalPages: response.totalPages,
        };

        for (const reservationGroup of this.reservationGroups) {
          if (!this.imageUrls.has(reservationGroup.eventId) && reservationGroup.hasImage) {
            this.loadImageUrls(reservationGroup.eventId);
          }
        }
      },
      error: error => {
        //console.error('Error loading users:', error);
        this.toastr.error(this.errorFormatter.format(error), 'Error loading ReservationGroups');
      },
    });
  }

  loadImageUrls(id: number): void {
    this.eventService.getImageById(id).subscribe(data => {
      const url = URL.createObjectURL(data);
      this.imageUrls.set(id, url);
    });
  }

  toEventTypeEnum(type: string): EventTypeEnum | undefined {
    return Object.values(EventTypeEnum).includes(type as EventTypeEnum) ? (type as EventTypeEnum) : undefined;
  }

  goToPage(page: number): void {
    this.loadReservationGroups(page);
  }

  getDateOnly(datetime: string): string {
    if (!datetime) {
      return '';
    }

    try {
      //format DD/MM/YYYY
      const [datePart] = datetime.split('T');
      const [day, month, year] = datePart.split('/');

      const date = new Date(+year, +month - 1, +day);

      return date.toLocaleDateString('en-GB', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
      });
    } catch (error) {
      console.error('Error parsing date:', datetime, error);
      return datetime;
    }
  }

  formatTime(timeString: string): string {
    if (!timeString) {
      return '';
    }

    try {
      const timePart = timeString.split('T')[1];
      if (!timePart) {
        return '';
      }

      const [hours, minutes] = timePart.split(':');

      return `${hours}:${minutes}`;
    } catch (error) {
      console.error('Error parsing time:', timeString, error);
      return timeString;
    }
  }

  get confirmationMessage(): string {
    if (!this.selectedReservationGroup || !this.selectedReservationGroup.seats) {
      return 'No reservation selected.';
    }
    let message: string =
      'this order for: \n' +
      this.selectedReservationGroup?.eventName +
      ' | ' +
      this.selectedReservationGroup?.artistName +
      ' with tickets:';

    for (const seat of this.selectedReservationGroup.seats) {
      message += '\n \t- ' + seat.seatType + ' - ' + seat.sectorName + ' ';
      if (seat.seatType === 'SEATING - ') {
        message += 'Row ' + seat.rowNumber + ' - Seat ' + seat.columnNumber;
      }
      message += 'Price: €' + seat.price.toFixed(2);
    }
    return message;
  }

  get reservationGroupCount(): string {
    if (this.pagination.totalItems === 0) {
      return 'No orders to show';
    }

    const from = (this.pagination.page - 1) * this.pagination.size + 1;
    const to = Math.min(this.pagination.page * this.pagination.size, this.pagination.totalItems);

    return `Showing ${from}–${to} of ${this.pagination.totalItems} orders`;
  }

  public getSingleTicket(reservationId: number): void {
    this.ticketService.getSingleTicket(reservationId);
  }
  public getAllTickets(orderId: number): void {
    console.log('Get all tickets for order', orderId);
    this.ticketService.getAllTickets(orderId);
  }
  public getInvoice(orderId: number): void {
    this.invoiceService.getInvoice(orderId);
  }
  public getCanceledInvoice(orderId: number): void {
    this.invoiceService.getCancelledInvoice(orderId);
  }
  public cancelOrder(): void {
    console.log('Cancel order');
    this.orderService.cancelOrder(this.selectedReservationGroup.orderNumber).subscribe({
      next: data => {
        this.toastr.success('Order cancelled', 'Success');
        this.loadReservationGroups(1);
        const url = window.URL.createObjectURL(data);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'cancellationInvoice.pdf';
        a.click();
        window.URL.revokeObjectURL(url);
      },

      error: error => {
        this.toastr.error(this.errorFormatter.format(error), 'Error Refunding Order');
      },
    });
  }
  public goToCheckoutWithBoughtTicket(reservation: ReservationGroupDto) {
    const reservationInfo: ReservationInfoDto = {
      performanceId: reservation.performanceId,
      reservationNumber: reservation.reservationNumber,
      seats: reservation.seats,
    };
    this.router.navigate(['/checkout'], {
      state: { reservationInfo: reservationInfo, eventName: reservation.eventName },
    });
  }
  public goToCheckoutWithSingleSeat(reservation: ReservationGroupDto, seat: SeatWithReservationIdDto) {
    const reservationInfo: ReservationInfoDto = {
      performanceId: reservation.performanceId,
      reservationNumber: reservation.reservationNumber,
      seats: [seat],
    };
    this.router.navigate(['/checkout'], {
      state: {
        reservationInfo: reservationInfo,
        isSingleTicket: true,
        singleTicketId: seat.seatId,
        seat: seat,
        eventName: reservation.eventName,
      },
    });
  }
  public calculateTotalPrice(reservation: ReservationGroupDto): number {
    let total = 0.0;
    for (const seat of reservation.seats) {
      total += seat.price;
    }
    return total;
  }
}
