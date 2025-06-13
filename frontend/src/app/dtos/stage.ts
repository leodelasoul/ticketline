import { SeatType } from '../enums/seat-type';

export class Stage {
  id: number;
  name: string;
  venueId: number;
}

export class StageWithSectorsAndSeats {
  id: number;
  name: string;
  venueId: number;
  venueName: string;
  sectors: SectorWithSeats[];
}

export class SectorWithSeats {
  id: number;
  name: string;
  seats: Seat[];
}

export class Seat {
  id: number;
  rowNumber: number;
  columnNumber: number;
  type: SeatType;
  sectorId: number;
}
