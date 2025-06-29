import { Component, OnDestroy, OnInit } from '@angular/core';
import { EventService } from '../../services/event.service';
import { EventTypeEnum } from '../../enums/event-type.enum';
import { AuthService } from '../../services/auth.service';
import { PaginatedResponse, Pagination } from '../../dtos/pagination';
import { EventListDto, EventSearchDto } from '../../dtos/event';
import { debounceTime, from, distinctUntilChanged, Subject } from 'rxjs';
import { ToastrService } from 'ngx-toastr';
import { ErrorFormatterService } from '../../services/error-formatter.service';
import { Performance } from '../../dtos/performance';
import { Options, ChangeContext, LabelType } from '@angular-slider/ngx-slider';
import { FormControl } from '@angular/forms';

@Component({
  selector: 'app-event',
  templateUrl: './event.component.html',
  styleUrls: ['./event.component.scss'],
  standalone: false,
})
export class EventComponent implements OnInit, OnDestroy {
  events: EventListDto[] = [];

  priceLower = 0;
  priceUpper = 1000;
  sliderOptions: Options = {
    floor: 0,
    ceil: 1000,
    noSwitching: true,
    translate: (value: number, label: LabelType): string => {
      switch (label) {
        case LabelType.Low:
          return `€${value}`;
        case LabelType.High:
          return `€${value}`;
        default:
          return `€${value}`;
      }
    },
  };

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

  advancedSearchTerm = '';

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
  searchControl = new FormControl('');
  priceChange$ = new Subject<void>();
  loadingEvents = false;

  constructor(
    private eventService: EventService,
    private authService: AuthService,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService
  ) {}

  ngOnInit(): void {
    this.isAdmin = this.authService.isLoggedIn() && this.authService.getUserRole() === 'ADMIN';
    if (this.authService.isLoggedIn()) {
      this.eventService.getPriceRange().subscribe({
        next: range => {
          this.priceLower = range.min;
          this.priceUpper = range.max;
          this.sliderOptions = {
            ...this.sliderOptions,
            floor: range.min,
            ceil: range.max,
          };
        },
        error: err => {
          console.error('Could not load price range', err);
        },
      });
    }

    this.searchControl.valueChanges.pipe(debounceTime(300), distinctUntilChanged()).subscribe({
      next: () => {
        this.loadEvents(1);
      },
    });
    this.priceChange$.pipe(debounceTime(300)).subscribe({
      next: () => {
        this.loadEvents(1);
      },
    });
    this.loadEvents(1);
    this.searchChangedObservable.pipe(debounceTime(300)).subscribe({
      next: () => {
        this.loadEvents(1);
      },
    });
  }

  loadEvents(page: number): void {
    this.loadingEvents = true;
    const useFilter =
      !this.isAdminView &&
      (this.advancedSearchTerm.length > 0 ||
        this.priceLower > this.sliderOptions.floor ||
        this.priceUpper < this.sliderOptions.ceil) &&
      this.authService.isLoggedIn();

    const backendCall = this.isAdminView
      ? this.eventService.search(page - 1, this.pagination.size, this.searchParams)
      : useFilter
        ? this.eventService.getFilteredEvents(
            page - 1,
            this.pagination.size,
            this.advancedSearchTerm,
            this.priceLower,
            this.priceUpper
          )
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
        this.loadingEvents = false;
      },
      error: error => {
        this.toastr.error(this.errorFormatter.format(error), 'Error loading events');
        this.loadingEvents = false;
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

  getDateOnly(datetime: string | null): string {
    return datetime ? datetime.split('T')[0] : '';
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

  isPastPerformance(startTime: string, duration: number = 0): boolean {
    if (!startTime) {
      return false;
    }

    try {
      // Convert from DD/MM/YYYY to YYYY-MM-DD
      const date = new Date(startTime.replace(/(\d{2})\/(\d{2})\/(\d{4})T/, '$3-$2-$1T'));

      if (isNaN(date.getTime())) {
        console.error('Invalid date created from:', startTime);
        return false;
      }

      const performanceEndDate = new Date(date.getTime() + duration * 60000); // 60000 ms = 1 minute

      const now = new Date();
      return performanceEndDate < now;
    } catch (error) {
      console.error('Error checking if performance is past:', startTime, error);
      return false;
    }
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

  onFilterChanged(): void {
    this.loadEvents(1);
  }

  onSliderChangeEnd(ctx: ChangeContext) {
    this.priceLower = ctx.value;
    this.priceUpper = ctx.highValue;
    this.onFilterChanged();
  }
}
