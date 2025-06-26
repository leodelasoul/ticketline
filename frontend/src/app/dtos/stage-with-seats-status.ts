import { SeatType } from '../enums/seat-type';
import { ReservationStatus } from '../enums/reservation-status.enum';

export class StageWithSectorsAndSeatsStatus {
  id: number;
  name: string;
  sectors: SectorWithSeatsStatus[];
}

export class SectorWithSeatsStatus {
  id: number;
  name: string;
  price: number;
  seats: SeatWithPerformanceAndStatus[];
}

export interface SeatWithPerformanceAndStatus {
  id: number;
  row: number;
  number: number;
  type: SeatType;
  reservationStatus: ReservationStatus | null;
  performanceId: number;
  userId?: number;
  ghostSeatAmount?: number;
}
