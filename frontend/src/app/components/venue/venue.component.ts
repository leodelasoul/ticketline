import { Component, OnInit } from '@angular/core';
import { Venue } from '../../dtos/venue';
import { Stage } from '../../dtos/stage';
import { VenueService } from '../../services/venue.service';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-venue',
  templateUrl: './venue.component.html',
  styleUrls: ['./venue.component.scss'],
  standalone: false,
})
export class VenueComponent implements OnInit {
  venues: Venue[] = [];
  error = false;
  errorMessage = '';
  selectedVenue: Venue | null = null;
  venueStages: Stage[] = [];
  loadingStages = false;
  expandedVenue: any = null;

  constructor(
    private venueService: VenueService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadVenues();
  }

  /**
   * Returns true if the authenticated user is an admin
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  /**
   * Loads all venues from the backend
   */
  loadVenues() {
    this.venueService.getVenues().subscribe({
      next: (venues: Venue[]) => {
        this.venues = venues;
      },
      error: err => {
        this.error = true;
        this.errorMessage = typeof err.error === 'object' ? err.error.error : err.error;
      },
    });
  }

  /**
   * Selects a venue to display its details and loads its stages
   * @param venue the venue to display details for
   */
  toggleVenueDetails(venue: any) {
    // If the same venue is clicked again, collapse it
    if (this.expandedVenue && this.expandedVenue.id === venue.id) {
      this.expandedVenue = null;
      return;
    }

    // Otherwise, expand the clicked venue
    this.expandedVenue = venue;
    this.selectedVenue = venue;
    this.loadStagesForVenue(venue.id);
  }

  /**
   * Loads stages for the selected venue
   * @param venueId the ID of the venue to load stages for
   */
  loadStagesForVenue(venueId: number) {
    this.loadingStages = true;
    this.venueStages = [];

    this.venueService.getVenueStages(venueId).subscribe({
      next: (stages: Stage[]) => {
        this.venueStages = stages;
        this.loadingStages = false;
      },
      error: err => {
        this.defaultServiceErrorHandling(err);
        this.loadingStages = false;
      },
    });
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

  /**
   * Navigates to the venue edit page
   * @param venue the venue to edit
   */
  editVenue(venue: Venue) {
    this.router.navigate(['/venue/edit', venue.id]);
  }
}
