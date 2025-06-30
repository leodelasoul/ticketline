import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { EventService } from '../../../services/event.service';
import { EventDto } from '../../../dtos/event';
import { Performance } from '../../../dtos/performance';
import { ToastrService } from 'ngx-toastr';
import { ErrorFormatterService } from '../../../services/error-formatter.service';
import { EventTypeEnum } from '../../../enums/event-type.enum';
import { CommonModule } from '@angular/common';
import { C } from '@angular/animations/animation_player.d-D5d9jwCX';

@Component({
  selector: 'app-event-detail-view',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './event-detail-view.component.html',
  styleUrl: './event-detail-view.component.scss',
})
export class EventDetailViewComponent implements OnInit {
  event: EventDto;
  performances: Performance[] = [];
  eventId: number;
  loading = true;
  loadingPerformances = false;
  imageUrl: string | null = null;
  fallbackImages: Map<EventTypeEnum, string> = new Map<EventTypeEnum, string>([
    [EventTypeEnum.CONCERT, '../../../../assets/fallbacks/concert.jpg'],
    [EventTypeEnum.KEYNOTE, '../../../../assets/fallbacks/keynote.jpg'],
    [EventTypeEnum.THEATER, '../../../../assets/fallbacks/theater.jpg'],
    [EventTypeEnum.MOVIE, '../../../../assets/fallbacks/movie.jpg'],
  ]);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private eventService: EventService,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.eventId = +params['id'];
      if (isNaN(this.eventId)) {
        this.toastr.error('Invalid event ID', 'Error');
        this.router.navigate(['/events']);
        return;
      }
      this.loadEventDetails();
    });
  }

  loadEventDetails(): void {
    this.loading = true;
    this.eventService.getEventById(this.eventId).subscribe({
      next: event => {
        this.event = event;
        this.loading = false;
        this.loadEventImage();
        this.loadEventPerformances();
      },
      error: error => {
        this.toastr.error(this.errorFormatter.format(error), 'Error loading event details');
        this.loading = false;
        this.router.navigate(['/events']);
      },
    });
  }

  loadEventImage(): void {
    if (this.event.hasImage) {
      this.eventService.getImageById(this.event.id).subscribe({
        next: blob => {
          this.imageUrl = URL.createObjectURL(blob);
        },
        error: () => {
          this.imageUrl = this.getFallbackImage();
        },
      });
    } else {
      this.imageUrl = this.getFallbackImage();
    }
  }

  loadEventPerformances(): void {
    this.loadingPerformances = true;
    this.eventService.getEventPerformances(this.eventId).subscribe({
      next: performances => {
        this.performances = performances;
        this.loadingPerformances = false;
      },
      error: error => {
        this.toastr.error(this.errorFormatter.format(error), 'Error loading performances');
        this.loadingPerformances = false;
      },
    });
  }

  getFallbackImage(): string {
    const eventType = this.toEventTypeEnum(this.event.type);

    const fallbackImage = eventType ? this.fallbackImages.get(eventType) : null;

    const result = eventType
      ? this.fallbackImages.get(eventType) || 'assets/images/other.jpg'
      : 'assets/images/other.jpg';
    console.log('Returning image path:', result);

    return result;
  }

  toEventTypeEnum(type: string): EventTypeEnum | undefined {
    return type ? EventTypeEnum[type.toUpperCase() as keyof typeof EventTypeEnum] : undefined;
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

  goBack(): void {
    this.router.navigate(['/event']);
  }

  isPastPerformance(startTime: string): boolean {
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

      const now = new Date();
      return date < now;
    } catch (error) {
      console.error('Error checking if performance is past:', startTime, error);
      return false;
    }
  }
}
