import { Component, OnInit, ViewChild } from '@angular/core';
import {
  AbstractControl,
  FormArray,
  FormGroup,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms';
import { EventService } from '../../../services/event.service';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { EventTypeEnum } from '../../../enums/event-type.enum';
import { map, Observable, of } from 'rxjs';
import { Venue } from '../../../dtos/venue';
import { VenueService } from '../../../services/venue.service';
import { ArtistService } from '../../../services/artist.service';
import { Artist } from '../../../dtos/artist';
import { Stage } from '../../../dtos/stage';
import { ErrorFormatterService } from '../../../services/error-formatter.service';
import { Sector } from '../../../dtos/sector';
import { StageService } from '../../../services/stage.service';
import { handleError } from '../../shared/pagination/helper.functions';

@Component({
  selector: 'app-event-create',
  templateUrl: './event-create.component.html',
  styleUrl: './event-create.component.scss',
  standalone: false,
})
export class EventCreateComponent implements OnInit {
  @ViewChild('imageInput') imageInputRef: any;

  constructor(
    private eventService: EventService,
    private venueService: VenueService,
    private artistService: ArtistService,
    private stageService: StageService,
    private formBuilder: UntypedFormBuilder,
    private router: Router,
    private authService: AuthService,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService
  ) {}

  imagePreview: string | ArrayBuffer = null;
  selectedFile: File | null = null;
  eventForm: UntypedFormGroup;
  selectedVenue: Venue | null = null;
  selectedIndex = 0;
  selectedVenueTouched = false;
  stagesOfSelectedVenue: Stage[] = null;
  today = new Date().toISOString().split('T')[0];

  eventTypes = Object.values(EventTypeEnum);

  ngOnInit(): void {
    const now = new Date();
    now.setSeconds(0, 0);
    this.today = now.toISOString().slice(0, 16);

    this.eventForm = this.formBuilder.group({
      title: ['', Validators.required],
      description: ['', [Validators.required, Validators.maxLength(1000)]],
      eventType: ['', Validators.required],
      venue: [null, Validators.required],
      performances: this.formBuilder.array([]),
    });

    this.addPerformance();

    this.eventForm.get('venue')?.valueChanges.subscribe(value => {
      if (!value || !value.id) {
        this.stagesOfSelectedVenue = [];

        const performances = this.eventForm.get('performances') as FormArray;

        for (const performanceGroup of performances.controls) {
          const sectorsFormArray = performanceGroup.get('sectorsWithPrices') as FormArray;

          if (sectorsFormArray && sectorsFormArray instanceof FormArray) {
            sectorsFormArray.clear();
          }
        }
      } else {
        this.loadStagesForSelectedVenue();
      }
    });
  }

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

  onSubmit() {
    console.log('submit form');
    console.log(this.eventForm.value);

    const formData = new FormData();
    formData.append(
      'event',
      new Blob([JSON.stringify(this.eventForm.value)], { type: 'application/json;charset=UTF-8' })
    );
    formData.append('image', this.selectedFile);
    this.eventService.createEvent(formData).subscribe({
      next: () => {
        this.router.navigate(['/event']);
        this.toastr.success(`Event "${this.eventForm.value.title}" created successfully`, 'Created');
      },
      error: error => {
        //this.toastr.error(this.errorFormatter.format(error), 'Error creating event');
        handleError(error, this.toastr);
      },
    });
  }

  removeImage(): void {
    this.imagePreview = null;
    this.selectedFile = null;
    if (this.imageInputRef) {
      this.imageInputRef.nativeElement.value = '';
    }
  }

  searchVenueSuggestions(input: string): Observable<Venue[]> {
    if (!input || input.length < 2) {
      return of([]);
    }
    return this.venueService.search(input).pipe(map(response => response));
  }

  formatVenue(venue: Venue | null): string {
    return venue ? `${venue.name} ${venue.country} ${venue.city} ${venue.zipCode} ${venue.street}` : '';
  }

  searchArtistSuggestions(input: string): Observable<Artist[]> {
    if (!input || input.length < 2) {
      return of([]);
    }
    return this.artistService.search(input).pipe(map(response => response));
  }

  formatArtist(artist: Artist | null): string {
    return artist ? `${artist.name} ` : '';
  }

  createPerformanceForm(): FormGroup {
    return this.formBuilder.group({
      artist: ['', Validators.required],
      startTime: ['', Validators.required],
      duration: ['', [Validators.required, Validators.min(0.01)]],
      genre: ['', [Validators.required, Validators.maxLength(100)]],
      stage: [null, Validators.required],
      sectorsWithPrices: this.formBuilder.array([]),
    });
  }

  get performances(): FormArray {
    return this.eventForm.get('performances') as FormArray;
  }

  addPerformance() {
    this.performances.push(this.createPerformanceForm());
    this.selectedIndex = this.performances.length - 1;
  }

  removePerformance(index: number) {
    this.performances.removeAt(index);

    if (this.selectedIndex >= this.performances.length) {
      this.selectedIndex = Math.max(0, this.performances.length - 1);
    }

    if (this.selectedIndex === index && this.performances.length > 0) {
      this.selectedIndex = Math.min(index, this.performances.length - 1);
    }
  }

  loadStagesForSelectedVenue() {
    if (this.eventForm.get('venue').value != null) {
      this.venueService.getVenueStages(this.eventForm.get('venue').value.id).subscribe({
        next: (response: Stage[]) => {
          this.stagesOfSelectedVenue = response;
        },
        error: error => {
          //console.error('Error loading users:', error);
          this.toastr.error(this.errorFormatter.format(error), 'Error loading stages');
        },
      });
    }
  }

  loadSectorsForSelectedStage(performanceIndex: number) {
    const stageId = this.performances.at(performanceIndex).get('stage')?.value?.id;

    console.log('Load sectors for stage id {} ', stageId);

    if (stageId) {
      this.stageService.getSectorsOfStageId(stageId).subscribe((sectors: Sector[]) => {
        const sectorArray = this.formBuilder.array(
          sectors.map(sector =>
            this.formBuilder.group({
              id: [sector.id],
              sectorName: [sector.name],
              price: [null, [Validators.required, Validators.min(0)]],
            })
          )
        );

        (this.performances.at(performanceIndex) as FormGroup).setControl('sectorsWithPrices', sectorArray);
      });
    }
  }

  formatPrice(sectorGroup: AbstractControl) {
    const value = sectorGroup.get('price')?.value;
    if (value != null && !isNaN(value)) {
      const formatted = parseFloat(value).toFixed(2);
      sectorGroup.get('price')?.setValue(formatted, { emitEvent: false });
    }
  }
}
