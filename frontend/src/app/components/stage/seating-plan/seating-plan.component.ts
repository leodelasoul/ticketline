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

      const seatsByRow = new Map<number, SeatWithPerformanceAndStatus[]>();

      // Find max row number
      let maxRow = 0;

      for (const seat of sector.seats) {
        maxRow = Math.max(maxRow, seat.row);

        if (!seatsByRow.has(seat.row)) {
          seatsByRow.set(seat.row, []);
        }
        seatsByRow.get(seat.row)?.push(seat);
      }

      // Sort seats in a row by seat number
      seatsByRow.forEach((seats, row) => {
        seats.sort((a, b) => a.number - b.number);
      });

      // Find the maximum number of seats in row
      let maxSeatsInRow = 0;
      seatsByRow.forEach(seats => {
        const seatsByPosition = new Map<number, SeatWithPerformanceAndStatus[]>();

        for (const seat of seats) {
          if (!seatsByPosition.has(seat.number)) {
            seatsByPosition.set(seat.number, []);
          }
          seatsByPosition.get(seat.number)?.push(seat);
        }

        // Calculate space needed for this row
        let totalSpaceNeeded = 0;

        seatsByPosition.forEach((positionSeats, positionNumber) => {
          // Count normal seats and ghost seats
          const regularSeats = positionSeats.filter(seat => seat.type !== SeatType.GHOST);
          const ghostSeats = positionSeats.filter(seat => seat.type === SeatType.GHOST);

          // space for regular seats
          if (regularSeats.length > 0) totalSpaceNeeded++;

          // space for each ghost seat
          totalSpaceNeeded += ghostSeats.length;
        });

        maxSeatsInRow = Math.max(maxSeatsInRow, totalSpaceNeeded);
      });

      // Initial empty grid
      const grid: (SeatWithPerformanceAndStatus | null)[][] = [];
      for (let i = 0; i <= maxRow; i++) {
        grid[i] = [];
        for (let j = 0; j < maxSeatsInRow; j++) {
          grid[i][j] = null;
        }
      }

      // Fill the grid by by filling rows with seats
      seatsByRow.forEach((seats, rowIndex) => {
        const seatsByPosition = new Map<number, SeatWithPerformanceAndStatus[]>();

        for (const seat of seats) {
          if (!seatsByPosition.has(seat.number)) {
            seatsByPosition.set(seat.number, []);
          }
          seatsByPosition.get(seat.number)?.push(seat);
        }

        // Calc each position and create array of seats
        const processedSeats: (SeatWithPerformanceAndStatus | null)[] = [];

        // Get position keys and sort them numerically
        const positionKeys = Array.from(seatsByPosition.keys()).sort((a, b) => a - b);

        for (const posKey of positionKeys) {
          const positionSeats = seatsByPosition.get(posKey) || [];

          // Separate regular seats and ghost seats
          const regularSeats = positionSeats.filter(seat => seat.type !== SeatType.GHOST);
          const ghostSeats = positionSeats.filter(seat => seat.type === SeatType.GHOST);

          if (regularSeats.length > 0) {
            const mainSeat = regularSeats[0];

            // Add the regular seat
            processedSeats.push(mainSeat);

            // Add ghost seats right after the regular seat with the same number
            const matchingGhostSeats = ghostSeats.filter(ghostSeat => ghostSeat.number === mainSeat.number);
            processedSeats.push(...matchingGhostSeats);

            // Add ghost seats to their correct positions
            const remainingGhostSeats = ghostSeats.filter(ghostSeat => ghostSeat.number !== mainSeat.number);
            remainingGhostSeats.forEach(ghostSeat => {
              const insertIndex = ghostSeat.number - 1;
              if (insertIndex >= 0 && insertIndex < processedSeats.length) {
                processedSeats.splice(insertIndex, 0, ghostSeat);
              } else {
                processedSeats.push(ghostSeat);
              }
            });
          } else if (ghostSeats.length > 0) {
            // If only ghost seats at this position, add them to their correct positions
            ghostSeats.forEach(ghostSeat => {
              const insertIndex = ghostSeat.number - 1;
              if (insertIndex >= 0 && insertIndex < processedSeats.length) {
                processedSeats.splice(insertIndex, 0, ghostSeat);
              } else {
                processedSeats.push(ghostSeat);
              }
            });
          }
        }

        // Place seats in the grid sequential
        for (let colIndex = 0; colIndex < processedSeats.length; colIndex++) {
          grid[rowIndex][colIndex] = processedSeats[colIndex];
        }
      });

      this.sectorGrids.set(sector.id, {
        rows: maxRow + 1,
        cols: maxSeatsInRow,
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

    // Sort entries by sector ID, ensures consistent display order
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
      ghost: seat.type === SeatType.GHOST,
      selected: this.isSeatSelected(seat),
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
      maxCols = Math.max(maxCols, sectorGrid.cols);
    });

    // Calculate width based on the number of columns, seat width, and margins
    // 32px seat width + 20px for row number + 30 for padding
    const calculatedWidth = maxCols > 0 ? maxCols * 32 + 20 + 30 : 300;

    // Padding
    return calculatedWidth + 30;
  }

  shouldRenderSeatContainer(row: (SeatWithPerformanceAndStatus | null)[], colIndex: number): boolean {
    // If column has a seat, render it
    if (row[colIndex] !== null) {
      return true;
    }

    // If this is column 0 and no seat, check if there are any seats in higher columns
    if (colIndex === 0) {
      return row.some((seat, idx) => idx > 0 && seat !== null);
    }

    // For other columns, check if there are any seats before and after this column
    const hasSeatBefore = row.some((seat, idx) => idx < colIndex && seat !== null);
    const hasSeatAfter = row.some((seat, idx) => idx > colIndex && seat !== null);

    // Only render empty spaces between seats
    return hasSeatBefore && hasSeatAfter;
  }

  getCompactRow(row: (SeatWithPerformanceAndStatus | null)[]): (SeatWithPerformanceAndStatus | null | 'ghost')[] {
    if (!row || row.length === 0) {
      return [];
    }

    const result: (SeatWithPerformanceAndStatus | null | 'ghost')[] = [];

    // Ghost seats with number 0 at the start of a row
    let startIndex = 0;
    for (let i = 0; i < row.length; i++) {
      const seat = row[i];
      if (seat && seat.type === SeatType.GHOST && seat.number === 0) {
        // Add ghost markers for seats with number 0
        result.push('ghost');
      } else {
        startIndex = i;
        break;
      }
    }

    // Find the first non-null seat index
    let firstSeatIndex = startIndex;
    while (firstSeatIndex < row.length && row[firstSeatIndex] === null) {
      firstSeatIndex++;
    }

    // If the row is all nulls after handling ghosts, return current state
    if (firstSeatIndex === row.length) {
      return result;
    }

    // Find the last non-null seat index
    let lastSeatIndex = row.length - 1;
    while (lastSeatIndex >= 0 && row[lastSeatIndex] === null) {
      lastSeatIndex--;
    }

    // Process the part of row that contains seats
    for (let i = firstSeatIndex; i <= lastSeatIndex; i++) {
      const seat = row[i];

      if (seat) {
        // Add regular seat
        result.push(seat);

        // If this seat has ghost seats, add the number of ghost markers after it
        if (seat.ghostSeatAmount && typeof seat.ghostSeatAmount === 'number') {
          for (let j = 0; j < seat.ghostSeatAmount; j++) {
            result.push('ghost');
          }
        }
      } else {
        // Empty spaces between seats
        result.push(null);
      }
    }

    return result;
  }

  toggleSeatSelection(seat: SeatWithPerformanceAndStatus): void {
    if (!seat) return;

    // No selection for unavailable- or Ghost-Seats
    if ((seat.reservationStatus !== null && seat.reservationStatus !== undefined) || seat.type === SeatType.GHOST) {
      return;
    }

    const index = this.selectedSeats.findIndex(s => s.id === seat.id);
    if (index !== -1) {
      // Seat already selected => remove it
      this.selectedSeats.splice(index, 1);
    } else {
      // Seat not selected => add it
      this.selectedSeats.push(seat);
    }
    console.log('Selected seats:', this.selectedSeats);
  }

  selectNextBestStandingSeat(sectorId: number): void {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats) return;

    const availableStandingSeats = sector.seats.filter(
      seat => seat.type === SeatType.STANDING && seat.reservationStatus === null
    );
    if (availableStandingSeats.length === 0) return;

    const nextBestSeat = availableStandingSeats[0];
    this.toggleSeatSelection(nextBestSeat);
  }

  isSeatSelected(seat: SeatWithPerformanceAndStatus): boolean {
    return this.selectedSeats.some(s => s.id === seat.id);
  }

  getSelectedStandingSpotCount(sectorId: number): number {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats) {
      return 0;
    }

    return this.selectedSeats.filter(
      selectedSeat =>
        sector.seats.some(sectorSeat => sectorSeat.id === selectedSeat.id) && selectedSeat.type === SeatType.STANDING
    ).length;
  }

  selectStandingSpot(sectorId: number): void {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats) {
      return;
    }

    // Get next available standing spot in sector
    const availableStandingSpots = sector.seats.filter(
      seat =>
        seat.type === SeatType.STANDING &&
        (seat.reservationStatus === null || seat.reservationStatus === undefined) &&
        !this.selectedSeats.some(selected => selected.id === seat.id)
    );

    if (availableStandingSpots.length > 0) {
      // Select the first available standing spot
      this.toggleSeatSelection(availableStandingSpots[0]);
    } else {
      this.toastService.info('No more standing spots available in this sector', 'Information');
    }
  }

  getAvailableStandingSpotCount(sectorId: number): number {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats) {
      return 0;
    }

    return sector.seats.filter(
      seat =>
        seat.type === SeatType.STANDING && (seat.reservationStatus === null || seat.reservationStatus === undefined)
    ).length;
  }

  unselectAllStandingSpots(sectorId: number, event: Event): void {
    // Prevent click event from spamming the parent
    event.stopPropagation();

    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats) {
      return;
    }

    // Find selected standing seats in sector
    const sectorSeatIds = sector.seats.filter(seat => seat.type === SeatType.STANDING).map(seat => seat.id);

    // Remove all selected seats that belong to sector
    this.selectedSeats = this.selectedSeats.filter(selectedSeat => !sectorSeatIds.includes(selectedSeat.id));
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

  getSectorName(seat: any): string {
    const sector = this.stage?.sectors.find(s => s.seats.some(seatItem => seatItem.id === seat.id));
    return sector ? sector.name : 'Unknown Sector';
  }

  getSeatPrice(seat: any): number {
    const sector = this.stage?.sectors.find(s => s.seats.some(seatItem => seatItem.id === seat.id));
    return sector ? sector.price : 0;
  }

  getTotalPrice(): number {
    return this.selectedSeats.reduce((total, seat) => {
      return total + this.getSeatPrice(seat);
    }, 0);
  }
}
