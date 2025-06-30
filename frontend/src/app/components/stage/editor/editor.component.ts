import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { StageService } from '../../../services/stage.service';
import { VenueStageWorkflowService } from '../../../services/venue-stage-workflow.service';
import {
  SeatWithPerformanceAndStatus,
  SectorWithSeatsStatus,
  StageWithSectorsAndSeatsStatus,
} from '../../../dtos/stage-with-seats-status';
import { SeatType } from '../../../enums/seat-type';
import { ReservationStatus } from '../../../enums/reservation-status.enum';
import { ToastrService } from 'ngx-toastr';
import { StageWithSectorsAndSeats } from 'src/app/dtos/stage';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Venue } from 'src/app/dtos/venue';

@Component({
  selector: 'app-stage-editor',
  templateUrl: './editor.component.html',
  styleUrls: ['./editor.component.scss'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
})
export class EditorComponent implements OnInit {
  stage: StageWithSectorsAndSeatsStatus | null = null;
  originalStage: StageWithSectorsAndSeats | null = null;
  loading = false;
  error: string | null = null;
  sectorGrids = new Map<number, { rows: number; cols: number; grid: (SeatWithPerformanceAndStatus | null)[][] }>();
  SeatType = SeatType;
  ReservationStatus = ReservationStatus;

  stageForm: FormGroup;
  isPreviewMode = false;
  stageId: number | null = null;
  nextSectorId = 1;

  // Add these properties to the class
  activeSeatMenu: SeatWithPerformanceAndStatus | null = null;
  menuPosition = { top: 0, left: 0 };
  previousSeatInRow: SeatWithPerformanceAndStatus | null = null;
  isWorkflowMode = false;
  venueFromWorkflow: Venue | null = null;

  constructor(
    private route: ActivatedRoute,
    private stageService: StageService,
    private router: Router,
    private toastService: ToastrService,
    private formBuilder: FormBuilder,
    private workflowService: VenueStageWorkflowService
  ) {
    this.stageForm = this.formBuilder.group({
      name: ['', [Validators.required, Validators.minLength(3)]],
      venueId: [0],
      venueName: [''],
    });
  }

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.isWorkflowMode = params['workflow'] === 'true';
      const isEditingInWorkflow = params['edit'] === 'true';

      if (this.isWorkflowMode) {
        // Get venue from workflow
        this.workflowService.getVenue().subscribe(venue => {
          if (venue) {
            this.venueFromWorkflow = venue;
            this.stageForm.patchValue({
              venueId: venue.id || 0,
              venueName: venue.name || '',
            });

            // If editing workflow mode, check for existing stage data
            if (isEditingInWorkflow) {
              this.workflowService.getStage().subscribe(existingStage => {
                if (existingStage) {
                  // Load existing stage data
                  this.originalStage = existingStage;
                  this.stageForm.patchValue({
                    name: existingStage.name,
                  });

                  // Convert
                  this.stage = this.mapToStageWithStatus(existingStage);
                  this.generateSectorGrids();

                  // Find highest sector ID for new sectors unique IDs
                  if (existingStage.sectors && existingStage.sectors.length > 0) {
                    this.nextSectorId = Math.max(...existingStage.sectors.map(s => s.id)) + 1;
                  }
                } else {
                  this.createEmptyStage();
                }
              });
            } else {
              this.createEmptyStage();
            }
          } else {
            // No venue in workflow, redirect back to venue creation
            this.toastService.warning('Please create a venue first', 'Workflow Error');
            this.router.navigate(['/venue/create'], { queryParams: { workflow: 'true' } });
          }
        });
      } else {
        // Non-workflow mode
        this.route.params.subscribe(params => {
          if (params[':stageId']) {
            this.stageId = +params[':stageId'];
            this.loadStage(this.stageId);
          } else {
            // Create empty stage
            this.createEmptyStage();
          }
        });
      }
    });
  }

  loadStage(stageId: number): void {
    this.loading = true;
    this.error = null;

    this.stageService.getStageWithSectorsAndSeats(stageId).subscribe({
      next: stageData => {
        this.originalStage = stageData;
        this.stageForm.patchValue({
          name: stageData.name,
          venueId: stageData.venueId,
          venueName: stageData.venueName,
        });

        // Find the highest sector ID to ensure new sectors get unique IDs
        if (stageData.sectors && stageData.sectors.length > 0) {
          this.nextSectorId = Math.max(...stageData.sectors.map(s => s.id)) + 1;
        }

        // Convert to StageWithSectorsAndSeatsStatus for the editor
        this.stage = this.mapToStageWithStatus(stageData);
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

  createEmptyStage(): void {
    const emptyStage: StageWithSectorsAndSeats = {
      id: 0,
      name: 'New Stage',
      venueId: 0,
      venueName: '',
      sectors: [],
    };

    this.originalStage = emptyStage;
    this.stage = this.mapToStageWithStatus(emptyStage);
    this.stageForm.patchValue({
      name: emptyStage.name,
    });
  }

  mapToStageWithStatus(stage: StageWithSectorsAndSeats): StageWithSectorsAndSeatsStatus {
    if (!stage) return null;

    return {
      id: stage.id,
      name: stage.name,
      sectors: stage.sectors.map(sector => ({
        id: sector.id,
        name: sector.name,
        price: 0,
        seats: sector.seats.map(seat => ({
          id: seat.id,
          row: seat.rowNumber,
          number: seat.columnNumber,
          type: seat.type,
          sectorId: seat.sectorId,
          performanceId: null,
          reservationStatus: null,
          userId: null,
          price: 0,
        })),
      })),
    };
  }

  mapFromStageWithStatus(
    stageWithStatus: StageWithSectorsAndSeatsStatus,
    venueId: number = 0,
    venueName: string = ''
  ): StageWithSectorsAndSeats {
    if (!stageWithStatus) return null;

    return {
      id: stageWithStatus.id,
      name: stageWithStatus.name,
      venueId: venueId,
      venueName: venueName,
      sectors: stageWithStatus.sectors.map(sector => ({
        id: sector.id,
        name: sector.name,
        seats: sector.seats.map(seat => ({
          id: seat.id,
          rowNumber: seat.row,
          columnNumber: seat.number,
          type: seat.type,
          sectorId: sector.id,
        })),
      })),
    };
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

  addSector(isStanding: boolean = false): void {
    if (!this.stage) return;

    const newSectorId = this.nextSectorId++;
    let newSector: SectorWithSeatsStatus = null;

    if (isStanding) {
      const standingSpots = [];
      const numSpots = 11;

      for (let i = 1; i < numSpots; i++) {
        standingSpots.push({
          id: this.getNextSeatId(),
          row: 1,
          number: i,
          type: this.SeatType.STANDING,
          reservationStatus: null,
        });
      }

      newSector = {
        id: newSectorId,
        name: `Sector ${newSectorId}`,
        price: 0,
        seats: standingSpots,
      };
    } else {
      const defaultSeat = {
        id: 1,
        row: 1,
        number: 1,
        type: SeatType.SEATING,
        performanceId: null,
        reservationStatus: null,
        userId: null,
        ghostSeatAmount: 0,
      };

      newSector = {
        id: newSectorId,
        name: `Sector ${newSectorId}`,
        price: 0,
        seats: [defaultSeat],
      };
    }

    this.stage.sectors.push(newSector);

    this.generateSectorGrids();
  }

  getNextSeatId(): number {
    let maxSeatId = 100000;

    // Find highest seat ID in all sectors
    if (this.stage && this.stage.sectors) {
      for (const sector of this.stage.sectors) {
        if (sector.seats && sector.seats.length > 0) {
          const sectorMaxId = Math.max(...sector.seats.map(seat => seat.id));
          maxSeatId = Math.max(maxSeatId, sectorMaxId);
        }
      }
    }

    return maxSeatId + 1;
  }

  togglePreviewMode(): void {
    const currentMode = this.isPreviewMode;
    this.isPreviewMode = !currentMode;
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

    // Sort entries by sector ID, ensures display order
    return entries.sort((a, b) => a.key - b.key);
  }

  getColumnArray(length: number): number[] {
    return Array.from({ length }, (_, i) => i);
  }

  getSeatClass(seat: SeatWithPerformanceAndStatus): { [key: string]: boolean } {
    const isUnavailable = seat.reservationStatus !== null && seat.reservationStatus !== undefined;
    const isGhost = seat.type === SeatType.GHOST;

    return {
      'seat-with-tooltip': true,
      seating: seat.type === SeatType.SEATING,
      standing: seat.type === SeatType.STANDING,
      ghost: isGhost && this.isPreviewMode,
      'ghost-edit-view': isGhost && !this.isPreviewMode,
      selected: false,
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
      const firstRow = sectorGrid?.grid[1];
      const isStandingSector = firstRow && firstRow[1]?.type === SeatType.STANDING;

      if (!isStandingSector) {
        maxCols = Math.max(maxCols, sectorGrid.cols);
      }
    });

    // Calculate width based on the number of columns, seat width, and margins
    // 32px seat width + 20px for row number + 30 for padding
    const calculatedWidth = maxCols > 0 ? maxCols * 32 + 20 + 30 : 300;

    // Ensure minimum width of 350px and add padding
    return Math.max(calculatedWidth, 350) + 30;
  }

  shouldRenderSeatContainer(row: (SeatWithPerformanceAndStatus | null)[], colIndex: number): boolean {
    // If column has seat, render it
    if (row[colIndex] !== null) {
      return true;
    }

    // If this is column 0 and no seat, check if there are any seats in higher columns
    if (colIndex === 0) {
      return row.some((seat, idx) => idx > 0 && seat !== null);
    }

    // IN other columns, check if there are seats before and after this column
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

  private handleError(error: any): void {
    const errorMessages = [];
    if (error.status === 400) {
      if (error.error?.errors || error.error) {
        const extractedError = error.error.errors ? error.error.errors : error.error;
        for (const field in extractedError) {
          // eslint-disable-next-line no-prototype-builtins
          if (extractedError.hasOwnProperty(field)) {
            const formattedField = field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase());
            errorMessages.push(`<strong>${formattedField}:</strong> ${extractedError[field]}`);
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
    return 0;
  }

  saveStage(): void {
    if (this.stageForm.invalid) {
      this.stageForm.markAllAsTouched();
      return;
    }

    // Update stage name from form
    if (this.stage) {
      this.stage.name = this.stageForm.get('name').value;
    }

    // Convert back to StageWithSectorsAndSeats for saving
    const stageToSave = this.mapFromStageWithStatus(
      this.stage,
      this.stageForm.get('venueId').value,
      this.stageForm.get('venueName').value
    );

    this.loading = true;

    if (this.isWorkflowMode) {
      // In workflow mode, store stage in workflow service and move to final confirmation
      this.workflowService.setStage(stageToSave);
      this.router.navigate(['/venue-stage/confirm']);
      this.loading = false;
    } else {
      // Normal mode - create or update operation
      if (this.stageId) {
        // Update existing stage
        this.stageService.updateStage(stageToSave).subscribe({
          next: updatedStage => {
            this.loading = false;
            this.toastService.success('Stage updated successfully', 'Success');
            this.router.navigate(['/stages']);
          },
          error: error => {
            this.loading = false;
            this.handleError(error);
          },
        });
      } else {
        // Create new stage
        this.stageService.createStage(stageToSave).subscribe({
          next: createdStage => {
            this.loading = false;
            this.toastService.success('Stage created successfully', 'Success');
            this.router.navigate(['/stages']);
          },
          error: error => {
            this.loading = false;
            this.handleError(error);
          },
        });
      }
    }
  }

  removeSector(sectorId: number): void {
    if (!this.stage) return;

    const sectorIndex = this.stage.sectors.findIndex(s => s.id === sectorId);
    if (sectorIndex !== -1) {
      this.stage.sectors.splice(sectorIndex, 1);
      this.sectorGrids.delete(sectorId);
    }
  }

  addRowAfter(sectorId: number): void {
    const sector = this.findSector(sectorId);
    if (!sector) return;

    const sectorGrid = this.sectorGrids.get(sectorId);
    if (!sectorGrid) return;

    // Calc new row number
    let newRowNumber = 0;
    if (sector.seats && sector.seats.length > 0) {
      // Find highest row number
      newRowNumber = Math.max(...sector.seats.map(seat => seat.row)) + 1;
    }

    // Create a new seat in the new row
    const newSeat = {
      id: Date.now(), //TODO: fix tempId
      row: newRowNumber,
      number: 1,
      type: this.SeatType.SEATING,
      sectorId: sectorId,
      performanceId: null,
      reservationStatus: null,
      userId: null,
      price: 0,
    };

    sector.seats.push(newSeat);

    this.generateSectorGrids();

    this.toastService.success(`Added new row ${newRowNumber} to ${sector.name}`, 'Row Added');
  }

  shouldShowAddFirstRowButton(sectorEntry: any): boolean {
    if (!sectorEntry || !sectorEntry.value || !sectorEntry.value.grid) {
      return true;
    }

    if (sectorEntry.value.grid.length === 0) {
      return true;
    }

    // Check if any row has seats
    return !sectorEntry.value.grid.some(row => this.hasSeatsInRow(row));
  }

  addSeatToRow(sectorId: number, rowIndex: number): void {
    const sector = this.findSector(sectorId);
    if (!sector) return;

    // Get the sector grid
    const sectorGrid = this.sectorGrids.get(sectorId);
    if (!sectorGrid || !sectorGrid.grid || rowIndex >= sectorGrid.grid.length) return;

    const row = sectorGrid.grid[rowIndex];
    if (!row) return;

    // Get row number from grid
    let actualRowNumber = 0;
    if (sector.seats && sector.seats.length > 0) {
      const seatInRow = sector.seats.find(seat => row.some(gridSeat => gridSeat && gridSeat.id === seat.id));

      if (seatInRow) {
        actualRowNumber = seatInRow.row;
      }
    }

    // Get highest seat number in row
    let highestSeatNumber = 0;
    sector.seats.forEach(seat => {
      if (seat.row === actualRowNumber && seat.number > highestSeatNumber) {
        highestSeatNumber = seat.number;
      }
    });

    // Create a new seat with the next number
    const newSeat = {
      id: Date.now(), // TODO: Fix tempid
      row: actualRowNumber,
      number: highestSeatNumber + 1,
      type: this.SeatType.SEATING,
      sectorId: sectorId,
      performanceId: null,
      reservationStatus: null,
      userId: null,
      price: 0,
    };

    sector.seats.push(newSeat);

    this.generateSectorGrids();

    this.toastService.success(
      `Added new seat ${newSeat.number} to row ${actualRowNumber} in ${sector.name}`,
      'Seat Added'
    );
  }

  openSeatMenu(seat: SeatWithPerformanceAndStatus, event: MouseEvent): void {
    event.preventDefault();
    event.stopPropagation();

    // Find previous seat in same row (for ghost number)
    this.previousSeatInRow = this.findPreviousSeatInRow(seat);

    // Clone seat to not mutate
    this.activeSeatMenu = { ...seat };

    // Position menu near clicked seat
    this.menuPosition = {
      top: event.clientY,
      left: event.clientX,
    };

    // Close menu clicking outside
    setTimeout(() => {
      document.addEventListener('click', this.handleOutsideClick);
    });
  }

  closeSeatMenu(): void {
    this.activeSeatMenu = null;
    document.removeEventListener('click', this.handleOutsideClick);
  }

  handleOutsideClick = (event: MouseEvent) => {
    // Check if click outside menu
    const menuElement = document.querySelector('.seat-menu-popup');
    if (menuElement && !menuElement.contains(event.target as Node)) {
      this.closeSeatMenu();
    }
  };

  toggleSeatType(event: Event): void {
    if (!this.activeSeatMenu) return;

    const isGhost = (event.target as HTMLInputElement).checked;

    if (isGhost) {
      this.activeSeatMenu.type = SeatType.GHOST;

      // Set column number to previous seat's column number or 0 if it's the first seat
      if (this.previousSeatInRow) {
        this.activeSeatMenu.number = this.previousSeatInRow.number;
      } else {
        // For the first seat in a row, we need to set it to 0
        // This ensures it's properly identified as a ghost seat at the start of a row
        this.activeSeatMenu.number = 0;
      }
    } else {
      this.activeSeatMenu.type = SeatType.SEATING;
    }
  }

  saveSeatChanges(): void {
    if (!this.activeSeatMenu || !this.stage) return;

    // Find sector of this seat
    const sector = this.stage.sectors.find(s => s.seats.some(seatItem => seatItem.id === this.activeSeatMenu.id));
    if (!sector) return;

    // Find the original seat in sector
    const originalSeatIndex = sector.seats.findIndex(s => s.id === this.activeSeatMenu.id);
    if (originalSeatIndex === -1) return;

    // Update seat props
    sector.seats[originalSeatIndex] = { ...this.activeSeatMenu };

    this.generateSectorGrids();

    this.closeSeatMenu();

    this.toastService.success('Seat updated successfully', 'Success');
  }

  findPreviousSeatInRow(seat: SeatWithPerformanceAndStatus): SeatWithPerformanceAndStatus | null {
    // Find sector of this seat
    const sector = this.stage?.sectors.find(s => s.seats.some(seatItem => seatItem.id === seat.id));
    if (!sector) return null;

    // Get seats in the same row
    const seatsInRow = sector.seats.filter(s => s.row === seat.row);

    seatsInRow.sort((a, b) => a.number - b.number);

    const currentIndex = seatsInRow.findIndex(s => s.id === seat.id);

    // Return previous seat or null for first seat
    return currentIndex > 0 ? seatsInRow[currentIndex - 1] : null;
  }

  removeSeat(): void {
    if (!this.activeSeatMenu || !this.stage) return;

    // Find sector of this seat
    const sector = this.stage.sectors.find(s => s.seats.some(seatItem => seatItem.id === this.activeSeatMenu.id));
    if (!sector) return;

    // Find seat index in sector
    const seatIndex = sector.seats.findIndex(s => s.id === this.activeSeatMenu.id);
    if (seatIndex === -1) return;

    // Remove  seat from sector
    sector.seats.splice(seatIndex, 1);

    this.generateSectorGrids();

    this.closeSeatMenu();

    this.toastService.success('Seat removed successfully', 'Success');
  }

  toggleSectorType(sectorId: number, event: any): void {
    const sector = this.findSector(sectorId);
    if (!sector) return;

    const isStanding = event.target.checked;

    if (!sector.seats || sector.seats.length === 0) return;

    sector.seats = [];

    if (isStanding) {
      const standingSpots = [];
      const numSpots = 10;

      for (let i = 0; i < numSpots; i++) {
        standingSpots.push({
          id: this.getNextSeatId(),
          row: 1,
          number: i,
          type: this.SeatType.STANDING,
          sectorId: sectorId,
          performanceId: null,
          reservationStatus: null,
          userId: null,
          price: 0,
        });
      }

      sector.seats = [...standingSpots];
    } else {
      const defaultSeat = {
        id: this.getNextSeatId(),
        row: 1,
        number: 1,
        type: this.SeatType.SEATING,
        sectorId: sectorId,
        performanceId: null,
        reservationStatus: null,
        userId: null,
        price: 0,
      };

      sector.seats = [defaultSeat];
    }

    this.generateSectorGrids();
  }

  addStandingSpot(sectorId: number): void {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats) return;

    const newSpot = {
      id: this.getNextSeatId(),
      row: 1,
      number: sector.seats.length + 1,
      type: this.SeatType.STANDING,
      sectorId: sectorId,
      performanceId: null,
      reservationStatus: null,
      userId: null,
      price: 0,
    };

    sector.seats.push(newSpot);

    this.generateSectorGrids();

    this.toastService.success('Standing spot added successfully', 'Success');
  }

  removeStandingSpot(sectorId: number): void {
    const sector = this.findSector(sectorId);
    if (!sector || !sector.seats || sector.seats.length <= 1) return;

    sector.seats.pop();

    this.generateSectorGrids();

    this.toastService.success('Standing spot removed successfully', 'Success');
  }

  cancelWorkflow(): void {
    if (this.isWorkflowMode) {
      this.workflowService.endWorkflow();
      this.toastService.info('Workflow cancelled', 'Info');
    }
    this.router.navigate(['/stages']);
  }

  hasSectors(): boolean {
    return this.stage && this.stage.sectors && this.stage.sectors.length > 0;
  }
}
