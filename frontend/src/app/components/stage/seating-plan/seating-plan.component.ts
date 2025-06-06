import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { StageService } from '../../../services/stage.service';
import { StageWithSectorsAndSeats, SectorWithSeats, Seat } from '../../../dtos/stage';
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
  stage: StageWithSectorsAndSeats | null = null;
  loading = false;
  error: string | null = null;
  sectorGrids = new Map<number, { rows: number; cols: number; grid: (Seat | null)[][] }>();
  SeatType = SeatType;

  constructor(
    private route: ActivatedRoute,
    private stageService: StageService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.loadStage(+params['id']);
      }
    });
  }

  loadStage(id: number): void {
    this.loading = true;
    this.error = null;

    this.stageService.getStageWithSectorsAndSeats(id).subscribe({
      next: stageData => {
        this.stage = stageData;
        this.generateSectorGrids();
        this.loading = false;
      },
      error: err => {
        console.error('Error loading stage data:', err);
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
        maxRow = Math.max(maxRow, seat.rowNumber);
        maxCol = Math.max(maxCol, seat.columnNumber);
      }

      // Create empty grid
      const grid: (Seat | null)[][] = [];
      for (let i = 0; i <= maxRow; i++) {
        grid[i] = [];
        for (let j = 0; j <= maxCol; j++) {
          grid[i][j] = null;
        }
      }

      // Fill grid with seats
      for (const seat of sector.seats) {
        grid[seat.rowNumber][seat.columnNumber] = seat;
      }

      this.sectorGrids.set(sector.id, {
        rows: maxRow + 1,
        cols: maxCol + 1,
        grid,
      });
    }
  }

  getSectorEntries(): { key: number; value: { rows: number; cols: number; grid: (Seat | null)[][] } }[] {
    const entries: { key: number; value: { rows: number; cols: number; grid: (Seat | null)[][] } }[] = [];

    this.sectorGrids.forEach((value, key) => {
      entries.push({ key, value });
    });

    // Sort entries by sector ID to ensure consistent display order
    return entries.sort((a, b) => a.key - b.key);
  }

  getColumnArray(length: number): number[] {
    return Array.from({ length }, (_, i) => i);
  }

  getSeatClass(seat: Seat): { [key: string]: boolean } {
    return {
      seat: true,
      seating: seat.type === SeatType.SEATING,
      standing: seat.type === SeatType.STANDING,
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

  hasSeatsInRow(row: (Seat | null)[]): boolean {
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
}