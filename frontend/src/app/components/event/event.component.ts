import { Component, OnDestroy, OnInit } from '@angular/core';
import { EventService } from '../../services/event.service';
import { NgIf, NgFor, DecimalPipe } from '@angular/common';
import { EventTypeEnum } from '../../enums/event-type.enum';
import { AuthService } from '../../services/auth.service';
import { FormsModule } from '@angular/forms';
import { ConfirmativeMethod } from '../../enums/user.enum';
import { NgbPagination } from '@ng-bootstrap/ng-bootstrap';
import { PaginatedResponse, Pagination } from '../../dtos/pagination';
import { UserListDto } from '../../dtos/user';
import { EventListDto, EventSearchDto } from '../../dtos/event';
import { debounceTime, from, Subject } from 'rxjs';
import { ToastrService } from 'ngx-toastr';
import { ErrorFormatterService } from '../../services/error-formatter.service';
import { error } from '@angular/compiler-cli/src/transformers/util';
import { end, start } from '@popperjs/core';
import { Performance } from '../../dtos/performance';
import { PaginationComponent } from '../../components/shared/pagination/pagination.component';

@Component({
  selector: 'app-event',
  templateUrl: './event.component.html',
  styleUrls: ['./event.component.scss'],
  standalone: false,
})
export class EventComponent implements OnInit, OnDestroy {
  events: EventListDto[];

  pagination: Pagination = {
    page: 1,
    size: 10,
    totalItems: 0,
    totalPages: 0,
  };

  searchParams: EventSearchDto = {
    searchTerm: '',
    type: '',
    dateAfter: undefined,
    dateBefore: undefined,
    priceHigherThan: undefined,
    priceLowerThan: undefined,
  };

  isAdmin = false;
  isAdminView = false;
  searchChangedObservable = new Subject<void>();

  imageUrls: Map<number, string> = new Map();

  fallbackImages: Map<EventTypeEnum, string> = new Map<EventTypeEnum, string>([
    [EventTypeEnum.CONCERT, '/assets/fallbacks/concert-thumbnail.webp'],
    [EventTypeEnum.MOVIE, '/assets/fallbacks/movie-thumbnail.webp'],
    [EventTypeEnum.THEATER, '/assets/fallbacks/theater-thumbnail.webp'],
    [EventTypeEnum.KEYNOTE, '/assets/fallbacks/keynote-thumbnail.webp'],
  ]);

  expandedEventId: number | null = null;
  performances: Performance[] = [];
  loadingPerformances = false;

  constructor(
    private eventService: EventService,
    private authService: AuthService,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService
  ) {}

  ngOnInit(): void {
    this.isAdmin = this.authService.isLoggedIn() && this.authService.getUserRole() === 'ADMIN';

    this.loadEvents(1);
    this.searchChangedObservable.pipe(debounceTime(300)).subscribe({
      next: () => {
        this.loadEvents(1);
      },
    });
  }

  loadEvents(page: number): void {
    const backendCall = this.isAdminView
      ? this.eventService.search(page - 1, this.pagination.size, this.searchParams)
      : this.eventService.getUpcomingEvents(page - 1, this.pagination.size);

    backendCall.subscribe({
      next: (response: PaginatedResponse<EventListDto>) => {
        this.events = response.content;
        this.pagination = {
          page: response.pageable.pageNumber + 1,
          size: response.pageable.pageSize,
          totalItems: response.totalElements,
          totalPages: response.totalPages,
        };

        for (const event of this.events) {
          if (!this.imageUrls.has(event.id) && event.hasImage) {
            this.loadImageUrls(event.id);
          }
        }
      },
      error: error => {
        //console.error('Error loading users:', error);
        this.toastr.error(this.errorFormatter.format(error), 'Error loading events');
      },
    });
  }

  goToPage(page: number): void {
    this.loadEvents(page);
  }

  goToPreviousPage(): void {
    if (this.pagination.page > 1) {
      this.goToPage(this.pagination.page - 1);
    }
  }

  goToNextPage(): void {
    if (this.pagination.page < this.pagination.totalPages) {
      this.goToPage(this.pagination.page + 1);
    }
  }

  getMiddlePages(): number[] {
    const current = this.pagination.page;
    const total = this.pagination.totalPages;

    const pages: number[] = [];

    const start = Math.max(2, current - 1);
    const end = Math.min(total - 1, current + 1);

    for (let i = start; i <= end; i++) {
      pages.push(i);
    }

    return pages;
  }

  getAllPages(): number[] {
    const middlePages = this.getMiddlePages();
    const result: number[] = [1];

    // Add middle pages
    for (const page of middlePages) {
      result.push(page);
    }

    // Add last page if needed
    if (this.pagination.totalPages > 1) {
      result.push(this.pagination.totalPages);
    }

    return result;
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

  toggleView(): void {
    this.isAdminView = !this.isAdminView;
    this.loadEvents(1);
  }

  get eventCount(): string {
    if (this.pagination.totalItems === 0) {
      return 'No events to show';
    }

    const from = (this.pagination.page - 1) * this.pagination.size + 1;
    const to = Math.min(this.pagination.page * this.pagination.size, this.pagination.totalItems);

    return `Showing ${from}–${to} of ${this.pagination.totalItems} events`;
  }

  onPageChange(page: number): void {
    this.pagination.page = page;
    this.loadEvents(page);
  }

  eventTypes = Object.values(EventTypeEnum);

  searchChanged() {
    this.searchChangedObservable.next();
  }

  public clearFilter() {
    this.searchParams = {
      searchTerm: '',
      type: '',
      dateAfter: undefined,
      dateBefore: undefined,
      priceHigherThan: undefined,
      priceLowerThan: undefined,
    };
    this.searchChangedObservable.next();
  }

  getDateOnly(datetime: string): string {
    return datetime.split('T')[0];
  }

  ngOnDestroy(): void {
    this.imageUrls.forEach(url => URL.revokeObjectURL(url));
    this.imageUrls.clear();
  }

  togglePerformances(eventId: number): void {
    if (this.expandedEventId === eventId) {
      // If already expanded, collapse it
      this.expandedEventId = null;
      this.performances = [];
    } else {
      // Otherwise, expand and load performances
      this.loadingPerformances = true;
      this.expandedEventId = eventId;

      this.eventService.getEventPerformances(eventId).subscribe({
        next: data => {
          this.performances = data;
          this.loadingPerformances = false;
        },
        error: error => {
          this.toastr.error(this.errorFormatter.format(error), 'Error loading performances');
          this.loadingPerformances = false;
          this.expandedEventId = null;
        },
      });
    }
  }

  formatTime(timeString: string): string {
    const date = new Date(timeString.replace(/(\d{2})\/(\d{2})\/(\d{4})T/, '$3-$2-$1T'));
    return date.toLocaleString();
  }

  isPreviousDisabled(): boolean {
    return this.pagination.page === 1;
  }

  isNextDisabled(): boolean {
    return this.pagination.page === this.pagination.totalPages;
  }

  isPageActive(page: number): boolean {
    return page === this.pagination.page;
  }
}
