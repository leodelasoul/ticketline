export interface SeatWithReservationIdDto {
  seatId: number;
  columnNumber: number;
  rowNumber: number;
  seatType: string;
  sectorName: string;
  reservationId: number;
  price: number;
}
