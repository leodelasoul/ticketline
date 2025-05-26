import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NgForm } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { Observable } from 'rxjs';
import { Venue } from '../../../dtos/venue';
import { VenueService } from '../../../services/venue.service';

@Component({
  selector: 'app-venue-edit',
  templateUrl: './venue-edit.component.html',
  styleUrl: './venue-edit.component.scss',
  standalone: false,
})
export class VenueEditComponent implements OnInit {
  venue: Venue = {
    id: 0,
    name: '',
    street: '',
    city: '',
    country: '',
    zipCode: '',
  };

  venue$: Observable<Venue> = new Observable<Venue>();
  isLoading: boolean = false;
  error = false;
  errorMessage = '';

  constructor(
    private venueService: VenueService,
    public router: Router,
    private route: ActivatedRoute,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.loadVenueData();
  }

  private loadVenueData(): void {
    const venueId = this.route.snapshot.params.id;
    this.isLoading = true;
    this.venueService.getVenueById(venueId).subscribe({
      next: (venue: Venue) => {
        this.venue = venue;
        this.isLoading = false;
      },
      error: err => {
        this.isLoading = false;
        this.defaultServiceErrorHandling(err);
      },
    });
  }

  public onSubmit(form: NgForm): void {
    if (form.valid) {
      this.isLoading = true;
      this.venue$ = this.venueService.updateVenue(this.venue);

      this.venue$.subscribe({
        next: () => {
          this.isLoading = false;
          this.toastr.success(`Venue ${this.venue.name} successfully updated.`, 'Success', {
            enableHtml: true,
            timeOut: 5000,
          });
          this.router.navigate(['/venue']);
        },
        error: error => {
          this.isLoading = false;
          if (error.status === 400 && error.error?.errors) {
            const errorMessages = [];

            for (const field in error.error.errors) {
              // eslint-disable-next-line no-prototype-builtins
              if (error.error.errors.hasOwnProperty(field)) {
                const formattedField = field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase());
                errorMessages.push(`<strong>${formattedField}:</strong> ${error.error.errors[field]}`);
              }
            }
            this.toastr.error(`<div class="text-left">${errorMessages.join('<br>')}</div>`, 'Validation Errors', {
              enableHtml: true,
              timeOut: 10000,
              closeButton: true,
            });
          } else {
            this.toastr.error(error.error?.message || error.message || 'An unexpected error occurred', 'Error', {
              enableHtml: true,
              timeOut: 5000,
            });
          }
        },
      });
    }
  }

  dynamicCssClassesForInput(ngModel: any): any {
    return {
      'form-control': true,
      'is-invalid': ngModel.invalid && (ngModel.dirty || ngModel.touched),
    };
  }

  /**
   * Error flag will be deactivated, which clears the error message
   */
  vanishError() {
    this.error = false;
  }

  /**
   * Default error handling
   * @param error the error to handle
   */
  private defaultServiceErrorHandling(error: any) {
    console.log(error);
    this.error = true;
    if (typeof error.error === 'object') {
      this.errorMessage = error.error.error;
    } else {
      this.errorMessage = error.error;
    }
  }

  // Add a navigation method for the cancel button
  navigateToVenues() {
    this.router.navigate(['/venue']);
  }
}
