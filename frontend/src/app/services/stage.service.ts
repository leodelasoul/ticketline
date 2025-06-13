import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { StageWithSectorsAndSeats, Stage } from '../dtos/stage';
import { Globals } from '../global/globals';
import { StageWithSectorsAndSeatsStatus } from '../dtos/stage-with-seats-status';

@Injectable({
  providedIn: 'root',
})
export class StageService {
  private stageBaseUri: string = this.globals.backendUri + '/stage';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {}

  /**
   * Get a stage with all its sectors and seats
   *
   * @param id the ID of the stage to fetch
   * @returns Observable with the stage including sectors and seats
   */
  getStageWithSectorsAndSeats(id: number): Observable<StageWithSectorsAndSeats> {
    return this.httpClient.get<StageWithSectorsAndSeats>(`${this.stageBaseUri}/${id}/with-sectors-and-seats`);
  }

  /**
   * Retrieves a stage with all its sectors, seats, and their current status for a specific performance
   *
   * @param performanceId The ID of the performance to fetch seat status information for
   * @returns Observable containing the stage with sectors, seats and their availability status
   */
  getStagesWithSeatsAndStatus(performanceId: number): Observable<StageWithSectorsAndSeatsStatus> {
    return this.httpClient.get<StageWithSectorsAndSeatsStatus>(
      `${this.stageBaseUri}/with-seats-status?performanceId=${performanceId}`
    );
  }
}
