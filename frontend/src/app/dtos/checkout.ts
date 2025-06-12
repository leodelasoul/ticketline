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
  phoneNumber: number;
  cardOwnerName: string;
  cardOwnerEmail: string;
  cardNumber: number;
  dateOfBirth: string;
  cvcNumber: number;
}
