import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NgForm } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { Observable } from 'rxjs';
import { Venue } from '../../../dtos/venue';
import { VenueService } from '../../../services/venue.service';

@Component({
  selector: 'app-venue-create',
  templateUrl: './venue-create.component.html',
  styleUrl: './venue-create.component.scss',
  standalone: false,
})
export class VenueCreateComponent implements OnInit {
  venue: Venue = {
    id: 0,
    name: '',
    street: '',
    city: '',
    country: '',
    zipCode: '',
  };

  isLoading: boolean = false;
  error = false;
  errorMessage = '';

  constructor(
    private venueService: VenueService,
    public router: Router,
    private route: ActivatedRoute,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {}

  public onSubmit(form: NgForm): void {
    if (form.valid) {
      this.isLoading = true;

      this.venueService.createVenue(this.venue).subscribe({
        next: createdVenue => {
          this.isLoading = false;
          this.toastr.success(`Venue ${createdVenue.name} successfully created.`, 'Success', {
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

  vanishError() {
    this.error = false;
  }

  private defaultServiceErrorHandling(error: any) {
    console.log(error);
    this.error = true;
    if (typeof error.error === 'object') {
      this.errorMessage = error.error.error;
    } else {
      this.errorMessage = error.error;
    }
  }

  navigateToVenues() {
    this.router.navigate(['/venue']);
  }
}
