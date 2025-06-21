import { Venue } from './venue';
import { SeatWithReservationIdDto } from './seat';
import { SeatWithPerformanceAndStatus } from './stage-with-seats-status';

export interface ReservationGroupDto {
  reservationNumber: number;
  orderNumber?: number;
  reservationStatus: string;
  artistName?: string;
  venue: Venue;
  eventId: number;
  eventName: string;
  hasImage: boolean;
  eventType: string;
  startTime: string;
  seats: SeatWithReservationIdDto[];
  reservationTimeStamp: string;
  performanceId: number;
  userId: number;
}

export interface ReservationInfoDto {
  performanceId: number;
  reservationNumber: number;
  seats: SeatWithReservationIdDto[];
}

export interface SeatReservationRequestDto {
  seats: SeatWithPerformanceAndStatus[];
}
