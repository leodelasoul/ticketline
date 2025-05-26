export class Venue {
  id: number;
  name: string;
  street: string;
  city: string;
  country: string;
  zipCode: string;

  constructor() {
    this.id = 0;
    this.name = '';
    this.street = '';
    this.city = '';
    this.country = '';
    this.zipCode = '';
  }
}
