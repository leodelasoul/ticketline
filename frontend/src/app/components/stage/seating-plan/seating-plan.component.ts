import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { StageService } from '../../../services/stage.service';
import { SeatWithPerformanceAndStatus, StageWithSectorsAndSeatsStatus } from '../../../dtos/stage-with-seats-status';
import { SeatType } from '../../../enums/seat-type';
import { CommonModule } from '@angular/common';
import { ReservationStatus } from '../../../enums/reservation-status.enum';
import { ReservationService } from 'src/app/services/reservation.service';
import { UserService } from 'src/app/services/user.service';
import { User } from 'src/app/dtos/user';
import { ToastrService } from 'ngx-toastr';
import { SeatReservationRequestDto } from 'src/app/dtos/reservation';
import { SeatWithReservationIdDto } from '../../../dtos/seat';

@Component({
  selector: 'app-seating-plan',
  templateUrl: './seating-plan.component.html',
  styleUrls: ['./seating-plan.component.scss'],
  standalone: true,
  imports: [CommonModule],
})
export class SeatingPlanComponent implements OnInit {
  stage: StageWithSectorsAndSeatsStatus | null = null;
  loading = false;
  error: string | null = null;
  sectorGrids = new Map<number, { rows: number; cols: number; grid: (SeatWithPerformanceAndStatus | null)[][] }>();
  SeatType = SeatType;
  ReservationStatus = ReservationStatus;

  // Add properties for seat selection
  selectedSeats: SeatWithPerformanceAndStatus[] = [];
  performanceId: number | null = null;
  currentUser: User;
  constructor(
    private route: ActivatedRoute,
    private stageService: StageService,
    private reservationService: ReservationService,
    private router: Router,
    private userService: UserService,
    private toastService: ToastrService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.performanceId = +params['id'];
        this.loadStageWithStatus(this.performanceId);
      }
    });
    this.userService.currentUser.subscribe(user => {
      this.currentUser = user;
    });
  }

  loadStageWithStatus(performanceId: number): void {
    this.loading = true;
    this.error = null;

    this.stageService.getStagesWithSeatsAndStatus(performanceId).subscribe({
      next: stageData => {
        this.stage = stageData;
        this.generateSectorGrids();
        this.loading = false;
      },
      error: err => {
        console.error('Error loading stage data with status:', err);
        this.error = 'Failed to load stage data. Please try again later.';
        this.loading = false;
      },
    });
  }

  generateSectorGrids(): void {
    this.sectorGrids.clear();

    if (!this.stage || !this.stage.sectors) {
      return;
    }

    for (const sector of this.stage.sectors) {
      if (!sector.seats || sector.seats.length === 0) {
        continue;
      }

      // Find max row and column numbers
      let maxRow = 0;
      let maxCol = 0;
      for (const seat of sector.seats) {
        maxRow = Math.max(maxRow, seat.row);
        maxCol = Math.max(maxCol, seat.number);
      }

      // Create empty grid
      const grid: (SeatWithPerformanceAndStatus | null)[][] = [];
      for (let i = 0; i <= maxRow; i++) {
        grid[i] = [];
        for (let j = 0; j <= maxCol; j++) {
          grid[i][j] = null;
        }
      }

      // Fill grid with seats
      for (const seat of sector.seats) {
        grid[seat.row][seat.number] = seat;
      }

      this.sectorGrids.set(sector.id, {
        rows: maxRow + 1,
        cols: maxCol + 1,
        grid,
      });
    }
  }

  getSectorEntries(): {
    key: number;
    value: { rows: number; cols: number; grid: (SeatWithPerformanceAndStatus | null)[][] };
  }[] {
    const entries: {
      key: number;
      value: { rows: number; cols: number; grid: (SeatWithPerformanceAndStatus | null)[][] };
    }[] = [];

    this.sectorGrids.forEach((value, key) => {
      entries.push({ key, value });
    });

    // Sort entries by sector ID to ensure consistent display order
    return entries.sort((a, b) => a.key - b.key);
  }

  getColumnArray(length: number): number[] {
    return Array.from({ length }, (_, i) => i);
  }

  getSeatClass(seat: SeatWithPerformanceAndStatus): { [key: string]: boolean } {
    const isUnavailable = seat.reservationStatus !== null && seat.reservationStatus !== undefined;

    return {
      'seat-with-tooltip': true,
      seating: seat.type === SeatType.SEATING,
      standing: seat.type === SeatType.STANDING,
      selected: this.isSeatSelected(seat),
      available: !isUnavailable,
      unavailable: isUnavailable,
    };
  }

  trackBySectorId(index: number, entry: { key: number; value: any }): number {
    return entry.key;
  }

  trackByRowIndex(index: number): number {
    return index;
  }

  findSector(id: number): any {
    if (!this.stage || !this.stage.sectors) return null;
    return this.stage.sectors.find(sector => sector.id === id);
  }

  hasSeatsInRow(row: (SeatWithPerformanceAndStatus | null)[]): boolean {
    return row.some(seat => seat !== null);
  }

  isStandingOnlySector(sectorId: number): boolean {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats || sector.seats.length === 0) {
      return false;
    }

    // Check if all seats in the sector are of type STANDING
    return sector.seats.every(seat => seat.type === this.SeatType.STANDING);
  }

  getStandingSpotCount(sectorId: number): number {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats) {
      return 0;
    }

    return sector.seats.filter(seat => seat.type === this.SeatType.STANDING).length;
  }

  getMaxSectorWidth(): number {
    let maxCols = 0;

    this.sectorGrids.forEach(sectorGrid => {
      maxCols = Math.max(maxCols, sectorGrid.cols - 1);
    });

    // Calculate width based on the number of columns, seat width, and margins
    // 40px seat width + 4px margin (2px on each side) + 30px for row number
    const calculatedWidth = maxCols > 0 ? maxCols * 44 + 30 : 300;

    // Add some padding to ensure there's enough space
    return calculatedWidth + 30;
  }

  shouldRenderSeatContainer(row: (SeatWithPerformanceAndStatus | null)[], colIndex: number): boolean {
    // If this column has a seat, render it
    if (row[colIndex] !== null) {
      return true;
    }

    // If this is column 0 and there's no seat, check if there are any seats in higher columns
    if (colIndex === 0) {
      return row.some((seat, idx) => idx > 0 && seat !== null);
    }

    // For other columns, check if there are any seats before and after this column
    const hasSeatBefore = row.some((seat, idx) => idx < colIndex && seat !== null);
    const hasSeatAfter = row.some((seat, idx) => idx > colIndex && seat !== null);

    // Only render empty spaces between actual seats
    return hasSeatBefore && hasSeatAfter;
  }

  getCompactRow(row: (SeatWithPerformanceAndStatus | null)[]): (SeatWithPerformanceAndStatus | null)[] {
    // Find the first non-null seat in the row
    const firstSeatIndex = row.findIndex(seat => seat !== null);

    // If there are no seats in the row, return an empty array
    if (firstSeatIndex === -1) {
      return [];
    }

    // Find the last non-null seat in the row
    const lastSeatIndex = row.lastIndexOf(row.filter(seat => seat !== null).pop());

    // Return only the portion of the row from the first seat to the last seat
    return row.slice(firstSeatIndex, lastSeatIndex + 1);
  }

  toggleSeatSelection(seat: SeatWithPerformanceAndStatus): void {
    if (!seat) return;

    // Don't allow selection of seats that are unavailable
    if (seat.reservationStatus !== null && seat.reservationStatus !== undefined) {
      return;
    }

    const index = this.selectedSeats.findIndex(s => s.id === seat.id);
    if (index !== -1) {
      // Seat already selected, remove it
      this.selectedSeats.splice(index, 1);
    } else {
      // Seat not selected, add it
      this.selectedSeats.push(seat);
    }
    console.log('Selected seats:', this.selectedSeats);
  }

  isSeatSelected(seat: SeatWithPerformanceAndStatus): boolean {
    return this.selectedSeats.some(s => s.id === seat.id);
  }

  hasSelectedSeats(): boolean {
    return this.selectedSeats.length > 0;
  }

  reserveSeats(): void {
    this.selectedSeats.forEach(seat => {
      seat.userId = this.currentUser.id;
    });

    this.reservationService
      .reserveOrBuySeats(
        {
          seats: this.selectedSeats as SeatWithPerformanceAndStatus[],
        } as SeatReservationRequestDto,
        false
      )
      .subscribe({
        next: () => {
          console.log('Seats reserved successfully!');
          this.selectedSeats = [];
          this.toastService.success('Seats reserved successfully!.', 'Success', {
            enableHtml: true,
            timeOut: 10000,
          });
          this.router.navigate(['/event']);
        },
        error: error => {
          this.handleError(error);
        },
      });
  }

  purchaseSeats(): void {
    console.log('Purchasing seats:', this.selectedSeats);

    this.selectedSeats.forEach(seat => {
      seat.userId = this.currentUser.id;
    });

    this.reservationService
      .reserveOrBuySeats(
        { seats: this.selectedSeats as SeatWithPerformanceAndStatus[] } as SeatReservationRequestDto,
        true
      )
      .subscribe({
        next: response => {
          const mappedSeats: SeatWithReservationIdDto[] = this.selectedSeats.map(seat => {
            const sector = this.stage!.sectors.find(sec => sec.seats.some(s => s.id === seat.id));

            return {
              seatId: seat.id,
              columnNumber: seat.number,
              rowNumber: seat.row,
              seatType: seat.type,
              sectorName: sector ? sector.name : '',
              reservationId: -1, //not known
              price: 0, //gets calculated in checkout
            };
          });
          const stateData = {
            seats: mappedSeats,
            performanceId: this.performanceId,
            reservationNumber: response,
          };
          this.selectedSeats = [];
          this.router.navigate(['/checkout'], { state: { stateData } });
        },
        error: error => this.handleError(error),
      });
  }

  private handleError(error: any): void {
    const errorMessages = [];
    if (error.status === 400) {
      if (error.error?.errors) {
        for (const field in error.error.errors) {
          // eslint-disable-next-line no-prototype-builtins
          if (error.error.errors.hasOwnProperty(field)) {
            const formattedField = field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase());
            errorMessages.push(`<strong>${formattedField}:</strong> ${error.error.errors[field]}`);
          }
        }
      }
      if (error.error?.globalerrors) {
        for (const field in error.error?.globalerrors) {
          // eslint-disable-next-line no-prototype-builtins
          if (error.error.globalerrors.hasOwnProperty(field)) {
            const formattedField = field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase());
            errorMessages.push(`<strong>${formattedField}:</strong> ${error.error.globalerrors[field]}`);
          }
        }
      }
      this.toastService.error(`<div class="text-left">${errorMessages.join('<br>')}</div>`, 'Validation Errors', {
        enableHtml: true,
        timeOut: 10000,
        closeButton: true,
      });
    } else {
      this.toastService.error(error.error?.message || error.message || 'An unexpected error occurred', 'Error', {
        enableHtml: true,
        timeOut: 5000,
      });
    }
  }
}
