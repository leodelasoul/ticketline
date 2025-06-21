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
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { ToastrModule, ToastrService } from 'ngx-toastr';
import { parseLocalDateToString } from '../../shared/pagination/helper.functions';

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
  selectedDate: string;
  minDateTime: string;
  selectedDateTouched = false;
  selectedEventTouched = false;
  toggleTouched = false;

  constructor(
    private newsService: NewsService,
    private eventService: EventService,
    private formBuilder: UntypedFormBuilder,
    private router: Router,
    private authService: AuthService,
    private toastr: ToastrService
  ) {}

  public onFileSelected(event: Event): void {
    const target = event.target as HTMLInputElement;
    if (target.files && target.files.length > 0) {
      const file = target.files[0];

      if (!file.type.startsWith('image/')) {
        this.toastr.error('Invalid image format! Please only upload images!');
        this.selectedFile = null;
        this.imagePreview = null;
        if (this.imageInputRef) {
          this.imageInputRef.nativeElement.value = '';
        }
        return;
      }

      this.selectedFile = file;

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
        news.expirationDate = parseLocalDateToString(this.selectedEvent.firstPerformanceDate);
      } else {
        const expiration = this.ensureTimeOrDefault(this.selectedDate);
        if (!expiration) {
          return;
        }
        news.expirationDate = expiration;
      }
      const dto = convertFromNewsToCreateDto(news);
      this.newsService.createNews(dto, this.selectedFile).subscribe({
        next: () => {
          this.router.navigate(['/news']);
          this.toastr.success(`News "${this.newsForm.value.title}" created successfully`, 'Created', {
            enableHtml: true,
            timeOut: 1000,
          });
        },
        error: error => this.handleError(error),
      });
    }
  }

  formatEvent(event: EventListDto | null): string {
    return event ? `${event.name} (${event.city})` : '';
  }

  private handleError(error: any) {
    this.error = true;

    let message = 'An unknown error occured';
    if (typeof error.error === 'object') {
      if (error.error.errors) {
        message = Object.values(error.error.errors).join('\n');
      } else {
        message = error.error.detail || error.error.message || error.error.error || 'An error occurred.';
      }
    } else if (typeof error.error === 'string') {
      message = error.error?.detail || error.error?.error || 'Validation error';
    }

    this.errorMessage = message;
    this.toastr.error(message, 'Error');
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

  onModeToggle() {
    this.toggleTouched = true;
  }

  private ensureTimeOrDefault(dateInput: string): string {
    if (!dateInput || !dateInput.includes('T')) {
      this.toastr.error('Please select a complete date and time.');
      this.selectedDate = null as any;
      setTimeout(() => (this.selectedDate = ''), 0);

      this.selectedDateTouched = false;
      return '';
    }
    if (!dateInput) throw new Error('No date provided');
    return formatDate(dateInput, "yyyy-MM-dd'T'HH:mm:ss", 'en-US');
  }
}
