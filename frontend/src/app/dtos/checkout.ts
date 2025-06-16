import { ReservationInfoDto } from './reservation';

export interface CheckoutDto {
  firstName: string;
  lastName: string;
  email: string;
  country: string;
  city: string;
  postalCode: string;
  phoneNumber: string;
  address: string;
  singleSeatId: string;
  reservationInfo: ReservationInfoDto;
}
