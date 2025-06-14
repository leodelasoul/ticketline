import { ReservationGroupDto } from './reservation';

export interface CheckoutExistingDataDto {
  firstName: string;
  lastName: string;
  email: string;
}

export interface CheckoutDto {
  firstName: string;
  lastName: string;
  email: string;
  country: string;
  city: string;
  postalCode: string;
  phoneNumber: string;
  address: string;
  reservationGroup: ReservationGroupDto;
}
