import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { Venue } from '../../../dtos/venue';
import { StageWithSectorsAndSeats } from '../../../dtos/stage';
import { VenueStageWorkflowService } from '../../../services/venue-stage-workflow.service';
import { CommonModule } from '@angular/common';
import { SeatType } from '../../../enums/seat-type';

@Component({
  selector: 'app-venue-stage-confirm',
  templateUrl: './confirm.component.html',
  styleUrls: ['./confirm.component.scss'],
  standalone: true,
  imports: [CommonModule],
})
export class VenueStageConfirmComponent implements OnInit {
  venue: Venue | null = null;
  stage: StageWithSectorsAndSeats | null = null;
  isLoading = false;
  error: string | null = null;

  constructor(
    private workflowService: VenueStageWorkflowService,
    private router: Router,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    // Check if workflow is active
    this.workflowService.isWorkflowActive().subscribe(active => {
      if (!active) {
        this.toastr.warning('Workflow is not active', 'Navigation Error');
        this.router.navigate(['/venue-stage/create']);
        return;
      }
    });

    // Get venue and stage from workflow service
    this.workflowService.getVenue().subscribe(venue => {
      this.venue = venue;
      if (!venue) {
        this.handleMissingData('venue');
      }
    });

    this.workflowService.getStage().subscribe(stage => {
      this.stage = stage;
      if (!stage) {
        this.handleMissingData('stage');
      }
    });
  }

  handleMissingData(type: string): void {
    this.toastr.warning(`Please create a ${type} first`, 'Workflow Error');
    if (type === 'venue') {
      this.router.navigate(['/venue/create'], { queryParams: { workflow: 'true' } });
    } else {
      this.router.navigate(['/stage/create'], { queryParams: { workflow: 'true' } });
    }
  }

  confirmAndSave(): void {
    if (!this.venue || !this.stage) {
      this.toastr.error('Missing venue or stage data', 'Error');
      return;
    }

    this.isLoading = true;
    this.error = null;

    // Ensure the stage has the venue ID
    if (this.stage) {
      this.stage.venueId = this.venue.id;
    }

    this.workflowService.saveVenueAndStage().subscribe({
      next: result => {
        this.isLoading = false;
        this.toastr.success('Venue and stage created successfully', 'Success');
        this.workflowService.endWorkflow();
        this.router.navigate(['/venue']);
      },
      error: err => {
        this.isLoading = false;
        this.error = err.error?.message || 'An error occurred while saving venue and stage';
        this.toastr.error(this.error, 'Error');
      },
    });
  }

  editVenue(): void {
    this.router.navigate(['/venue/create'], { queryParams: { workflow: 'true' } });
  }

  editStage(): void {
    this.router.navigate(['/stage/create'], { queryParams: { workflow: 'true', edit: 'true' } });
  }

  cancel(): void {
    if (confirm('Are you sure you want to cancel? All your changes will be lost.')) {
      this.workflowService.endWorkflow();
      this.toastr.info('Workflow cancelled', 'Info');
      this.router.navigate(['/venue']);
    }
  }

  getTotalSeats(): number {
    if (!this.stage || !this.stage.sectors) {
      return 0;
    }

    return this.stage.sectors.reduce((total, sector) => total + this.getActualSeatCount(sector), 0);
  }

  getStandingSectors(): number {
    if (!this.stage || !this.stage.sectors) {
      return 0;
    }

    return this.stage.sectors.filter(sector => sector.seats?.some(seat => seat.type === 'STANDING') || false).length;
  }

  getSeatingSectors(): number {
    if (!this.stage || !this.stage.sectors) {
      return 0;
    }

    return this.stage.sectors.filter(sector => sector.seats?.some(seat => seat.type === 'SEATING') || false).length;
  }

  isStandingSector(sector: any): boolean {
    return sector.seats?.some(seat => seat.type === 'STANDING') || false;
  }

  getActualSeatCount(sector: any): number {
    if (!sector.seats) {
      return 0;
    }
    return sector.seats.filter(seat => seat.type !== SeatType.GHOST).length;
  }
}
