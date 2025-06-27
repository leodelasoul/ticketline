import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { Venue } from '../dtos/venue';
import { StageWithSectorsAndSeats } from '../dtos/stage';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Globals } from '../global/globals';

export interface VenueAndStageDto {
  venue: Venue;
  stage: StageWithSectorsAndSeats;
}

@Injectable({
  providedIn: 'root',
})
export class VenueStageWorkflowService {
  private venueSubject = new BehaviorSubject<Venue | null>(null);
  private stageSubject = new BehaviorSubject<StageWithSectorsAndSeats | null>(null);
  private workflowActiveSubject = new BehaviorSubject<boolean>(false);
  private venueBaseUri: string = this.globals.backendUri + '/venue';
  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {}

  setVenue(venue: Venue): void {
    this.venueSubject.next(venue);
  }

  getVenue(): Observable<Venue | null> {
    return this.venueSubject.asObservable();
  }

  setStage(stage: StageWithSectorsAndSeats): void {
    this.stageSubject.next(stage);
  }

  getStage(): Observable<StageWithSectorsAndSeats | null> {
    return this.stageSubject.asObservable();
  }

  startWorkflow(): void {
    this.workflowActiveSubject.next(true);
  }

  endWorkflow(): void {
    this.workflowActiveSubject.next(false);
    this.venueSubject.next(null);
    this.stageSubject.next(null);
  }

  isWorkflowActive(): Observable<boolean> {
    return this.workflowActiveSubject.asObservable();
  }

  // Submit
  saveVenueAndStage(): Observable<VenueAndStageDto> {
    const venueAndStage: VenueAndStageDto = {
      venue: this.venueSubject.value,
      stage: this.stageSubject.value,
    };

    return this.httpClient.post<VenueAndStageDto>(`${this.venueBaseUri}/with-stage`, venueAndStage);
  }
}
