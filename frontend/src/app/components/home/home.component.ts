import { Component, OnInit, AfterViewInit, ViewChild } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { TopEventDto } from '../../dtos/event';
import { debounceTime, Subject } from 'rxjs';
import { EventService } from '../../services/event.service';
import { ToastrService } from 'ngx-toastr';
import { ErrorFormatterService } from '../../services/error-formatter.service';
import { EventTypeEnum } from '../../enums/event-type.enum';
import { ChartConfiguration, ChartEvent, ChartType } from 'chart.js';
import { ChangeDetectorRef } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { Router } from '@angular/router';
import { User } from 'src/app/dtos/user';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false,
})
export class HomeComponent implements OnInit {
  @ViewChild(BaseChartDirective) chart: BaseChartDirective;

  constructor(
    private eventService: EventService,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService,
    private cdRef: ChangeDetectorRef,
    private router: Router
  ) {}

  events: TopEventDto[] = [];
  searchType: string = '';
  searchMonth: string = '';
  searchChangedObservable = new Subject<void>();
  imageUrls: Map<number, string> = new Map();

  eventNames: string[] = [];
  soldTickets: number[] = [];
  activeEventId: number | null = null;

  chartType: ChartType = 'doughnut';
  chartData: ChartConfiguration['data'] = {
    labels: this.eventNames,
    datasets: [
      {
        label: 'Tickets Sold',
        data: this.soldTickets,
      },
    ],
  };

  chartOptions: ChartConfiguration['options'] = {
    responsive: true,
    animation: {
      duration: 1000,
      easing: 'easeOutQuad',
    },
    layout: {
      padding: {
        top: 0,
        right: 30,
      },
    },
    plugins: {
      title: {
        display: false,
      },
      legend: {
        position: 'left',
        labels: {
          font: { size: 12 },
        },
      },
      tooltip: {
        enabled: true,
        mode: 'nearest',
        intersect: true,
        callbacks: {
          label: ctx => `${ctx.label}: ${ctx.raw} tickets`,
        },
      },
    },
  };

  fallbackImages: Map<EventTypeEnum, string> = new Map<EventTypeEnum, string>([
    [EventTypeEnum.CONCERT, '/assets/fallbacks/concert-thumbnail.webp'],
    [EventTypeEnum.MOVIE, '/assets/fallbacks/movie-thumbnail.webp'],
    [EventTypeEnum.THEATER, '/assets/fallbacks/theater-thumbnail.webp'],
    [EventTypeEnum.KEYNOTE, '/assets/fallbacks/keynote-thumbnail.webp'],
  ]);

  months: string[] = [
    'January',
    'February',
    'March',
    'April',
    'May',
    'June',
    'July',
    'August',
    'September',
    'October',
    'November',
    'December',
  ];
  backgroundColor: [
    'rgb(255, 99, 132)',
    'rgb(54, 162, 235)',
    'rgb(255, 205, 86)',
    'rgb(75, 192, 192)',
    'rgb(153, 102, 255)',
    'rgb(255, 159, 64)',
    'rgb(201, 203, 207)',
    'rgb(100, 181, 246)',
    'rgb(255, 112, 67)',
    'rgb(156, 204, 101)',
  ];

  eventTypes = Object.values(EventTypeEnum);

  ngOnInit() {
    console.log('HomeComponent initialized');
    this.searchMonth = this.months[new Date().getMonth()];
    this.chartOptions.onHover = this.onChartHover;

    this.loadEvents();
    this.searchChangedObservable.pipe(debounceTime(300)).subscribe({
      next: () => {
        this.loadEvents();
      },
    });
  }

  searchChanged() {
    this.searchChangedObservable.next();
  }

  loadEvents(): void {
    this.eventService.getTopTenEvents(this.searchType, this.searchMonth).subscribe({
      next: (response: TopEventDto[]) => {
        this.events = response;
        for (const event of this.events) {
          if (!this.imageUrls.has(event.id) && event.hasImage) {
            this.loadImageUrls(event.id);
          }
        }

        this.eventNames = this.events.map(e => e.name);
        this.soldTickets = this.events.map(e => e.ticketsSold);

        this.chartData = {
          labels: this.eventNames,
          datasets: [
            {
              label: 'Tickets Sold',
              data: this.soldTickets,
              backgroundColor: this.backgroundColor,
              borderWidth: 1,
              hoverOffset: 50,
            },
          ],
        };
      },
      error: error => {
        this.toastr.error(this.errorFormatter.format(error), 'Error loading events');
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

  onChartHover = (event: ChartEvent, elements: any[]) => {
    if (elements.length > 0) {
      const index = elements[0].index;
      this.activeEventId = index;
    } else {
      this.activeEventId = null;
    }
    this.cdRef.detectChanges();
  };

  highlightChartSegment(index: number): void {
    if (this.chart && this.chart.chart) {
      this.chart.chart.setActiveElements([{ datasetIndex: 0, index: index }]);
      this.activeEventId = index;
      this.chart.chart.update();
    }
  }

  clearChartHighlight(): void {
    if (this.chart && this.chart.chart) {
      this.chart.chart.setActiveElements([]);
      this.activeEventId = null;
      this.chart.chart.update();
    }
  }

  navigateToEventDetail(eventId: number): void {
    this.router.navigate(['/event', eventId]);
  }
}
