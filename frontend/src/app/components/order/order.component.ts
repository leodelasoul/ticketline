import { Component, OnInit } from '@angular/core';
import { ReservationGroupDto } from '../../dtos/reservation';
import { AuthService } from '../../services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { ErrorFormatterService } from '../../services/error-formatter.service';
import { ReservationService } from '../../services/reservation.service';
import { PaginatedResponse, Pagination } from '../../dtos/pagination';
import { EventTypeEnum } from '../../enums/event-type.enum';
import { EventService } from '../../services/event.service';


@Component({
  selector: 'app-order',
  templateUrl: './order.component.html',
  styleUrl: './order.component.scss',
  standalone: false,
})

export class OrderComponent implements OnInit {
  reservationGroups: ReservationGroupDto[];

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
    private authService: AuthService,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService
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

}
