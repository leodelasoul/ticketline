import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { StageService } from '../../../services/stage.service';
import { SeatWithStatus, StageWithSectorsAndSeatsStatus } from '../../../dtos/stage-with-seats-status';
import { SeatType } from '../../../enums/seat-type';
import { CommonModule } from '@angular/common';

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
  sectorGrids = new Map<number, { rows: number; cols: number; grid: (SeatWithStatus | null)[][] }>();
  SeatType = SeatType;

  // Add properties for seat selection
  selectedSeats: SeatWithStatus[] = [];
  performanceId: number | null = null;

  constructor(
    private route: ActivatedRoute,
    private stageService: StageService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.performanceId = +params['id'];
        this.loadStageWithStatus(this.performanceId);
      }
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
      const grid: (SeatWithStatus | null)[][] = [];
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

  getSectorEntries(): { key: number; value: { rows: number; cols: number; grid: (SeatWithStatus | null)[][] } }[] {
    const entries: { key: number; value: { rows: number; cols: number; grid: (SeatWithStatus | null)[][] } }[] = [];

    this.sectorGrids.forEach((value, key) => {
      entries.push({ key, value });
    });

    // Sort entries by sector ID to ensure consistent display order
    return entries.sort((a, b) => a.key - b.key);
  }

  getColumnArray(length: number): number[] {
    return Array.from({ length }, (_, i) => i);
  }

  getSeatClass(seat: SeatWithStatus): { [key: string]: boolean } {
    return {
      seat: true,
      seating: seat.type === SeatType.SEATING,
      standing: seat.type === SeatType.STANDING,
      selected: this.isSeatSelected(seat),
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

  hasSeatsInRow(row: (SeatWithStatus | null)[]): boolean {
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
    const calculatedWidth = maxCols > 0 ? maxCols * 44 + 30 : 300; // Default width if no columns

    // Add some padding to ensure there's enough space
    return calculatedWidth + 30;
  }

  shouldRenderSeatContainer(row: (SeatWithStatus | null)[], colIndex: number): boolean {
    // If this column has a seat, we should render it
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

  getCompactRow(row: (SeatWithStatus | null)[]): (SeatWithStatus | null)[] {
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

  // New methods for seat selection
  toggleSeatSelection(seat: SeatWithStatus): void {
    if (!seat) return;

    const index = this.selectedSeats.findIndex(s => s.id === seat.id);
    if (index !== -1) {
      // Seat is already selected, remove it
      this.selectedSeats.splice(index, 1);
    } else {
      // Seat is not selected, add it
      this.selectedSeats.push(seat);
    }
    console.log('Selected seats:', this.selectedSeats);
  }

  isSeatSelected(seat: SeatWithStatus): boolean {
    return this.selectedSeats.some(s => s.id === seat.id);
  }

  hasSelectedSeats(): boolean {
    return this.selectedSeats.length > 0;
  }

  reserveSeats(): void {
    console.log('Reserving seats:', this.selectedSeats);
    // Here you would implement the actual reservation logic
  }

  purchaseSeats(): void {
    console.log('Purchasing seats:', this.selectedSeats);
    // Here you would implement the actual purchase logic
  }
}
