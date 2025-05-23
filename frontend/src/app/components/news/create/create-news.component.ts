import { Component, OnInit, ViewChild } from '@angular/core';
import { convertFromNewsToCreateDto } from '../../../dtos/news';
import { NewsService } from '../../../services/news.service';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { EventService } from '../../../services/event.service';
import { map, Observable, of } from 'rxjs';
import { convertEventListDtoToEvent, EventListDto, EventSearchDto } from '../../../dtos/event';
import { formatDate } from '@angular/common';

@Component({
  selector: 'app-create-news',
  templateUrl: './create-news.component.html',
  standalone: false,
  styleUrls: ['./create-news.component.scss'],
})
export class CreateNewsComponent implements OnInit {
  @ViewChild('imageInput') imageInputRef: any;

  submitted = false;
  error = false;
  errorMessage = '';
  imagePreview: string | ArrayBuffer = null;
  selectedFile: File | null = null;
  newsForm: UntypedFormGroup;
  selectedEvent: EventListDto | null = null;
  isDateMode: boolean = false;
  selectedDate: Date | null = null;
  minDateTime: string;

  constructor(
    private newsService: NewsService,
    private eventService: EventService,
    private formBuilder: UntypedFormBuilder,
    private router: Router,
    private authService: AuthService
  ) {}

  public onFileSelected(event: Event): void {
    const target = event.target as HTMLInputElement;
    if (target.files && target.files.length > 0) {
      this.selectedFile = target.files[0];

      const reader = new FileReader();
      reader.onload = (e: any) => {
        this.imagePreview = e.target.result;
      };
      reader.readAsDataURL(this.selectedFile);
    }
  }

  searchEventSuggestions(input: string): Observable<EventListDto[]> {
    if (!input || input.length < 2) {
      return of([]);
    }

    const searchParams: EventSearchDto = {
      searchTerm: input,
      onlyUpcoming: true,
    };

    return this.eventService.search(0, 5, searchParams).pipe(map(response => response.content));
  }
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  onSubmit() {
    this.submitted = true;
    if (this.newsForm.valid && this.isAdmin()) {
      const date = new Date();

      const formData = this.newsForm.value;
      const news = {
        id: 0,
        title: formData.title,
        summary: formData.summary,
        article: formData.article,
        publishDate: date.toISOString().slice(0, 19),
        event: null,
        image: '',
        expirationDate: null,
      };
      if (!this.isDateMode) {
        news.event = convertEventListDtoToEvent(this.selectedEvent);
        news.expirationDate = this.parseEventDate(this.selectedEvent.firstPerformanceDate);
      } else {
        news.expirationDate = formatDate(this.selectedDate, "yyyy-MM-dd'T'HH:mm:ss", 'en-US');
      }
      const dto = convertFromNewsToCreateDto(news);
      this.newsService.createNews(dto, this.selectedFile).subscribe({
        next: () => this.router.navigate(['/news']),
        error: error => this.handleError(error),
      });
    }
  }

  formatEvent(event: EventListDto | null): string {
    return event ? `${event.name} (${event.city})` : '';
  }

  /**
   * Error flag will be deactivated, which clears the error News
   */
  vanishError() {
    this.error = false;
  }

  private handleError(error: any) {
    console.error(error);
    this.error = true;
    if (typeof error.error === 'object') {
      this.errorMessage = error.error.error || 'An error occured.';
    } else {
      this.errorMessage = error.error || 'unknown error';
    }
  }

  ngOnInit(): void {
    this.newsForm = this.formBuilder.group({
      title: ['', Validators.required],
      summary: ['', Validators.required],
      article: ['', Validators.required],
    });
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    tomorrow.setSeconds(0, 0);
    this.minDateTime = tomorrow.toISOString().slice(0, 16);
  }

  removeImage(): void {
    this.imagePreview = null;
    this.selectedFile = null;
    if (this.imageInputRef) {
      this.imageInputRef.nativeElement.value = '';
    }
  }

  private parseEventDate(dateStr: string): string {
    const [day, month, yearTime] = dateStr.split('/');
    const [year, time] = yearTime.split('T');
    const formatted = `${year}-${month}-${day}T${time}`;
    const parsedDate = new Date(formatted);
    return formatDate(parsedDate, "yyyy-MM-dd'T'HH:mm:ss", 'en-US');
  }
}
