import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CheckoutService } from '../../services/checkout.service';
import { AuthService } from '../../services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { Router } from '@angular/router';
import { ReservationGroupDto } from '../../dtos/reservation';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-checkout',
  templateUrl: './checkout.component.html',
  imports: [FormsModule, CommonModule],
  styleUrls: ['./checkout.component.scss'],
})
export class CheckoutComponent implements OnInit {
  checkoutData = {
    firstName: '',
    lastName: '',
    email: '',
    country: '',
    city: '',
    postalCode: '',
    phoneNumber: '',
    address: '',
    reservationGroup: null as ReservationGroupDto | null,
  };
  paydata = {
    cardName: '',
    cardNumber: '',
    expiryDate: '',
    cvc: '',
  };

  seatPricesMap: Map<number, number> = new Map<number, number>();
  totalSeatPriceCounter: number = 0;

  constructor(
    private checkoutService: CheckoutService,
    private authService: AuthService,
    private toastr: ToastrService,
    private router: Router
  ) {}

  ngOnInit() {
    const nav = this.router.getCurrentNavigation();
    const fromRouter = nav?.extras?.state as ReservationGroupDto | undefined;
    const fromHistory = history.state as { reservationGroup?: ReservationGroupDto };

    this.checkoutData.reservationGroup = fromRouter ?? fromHistory.reservationGroup ?? null;

    if (this.checkoutData.reservationGroup) {
      this.checkoutService.getPriceForSeats(this.checkoutData.reservationGroup).subscribe({
        next: prices => {
          console.log('aldskfjaödskf');
          this.seatPricesMap = prices;
          this.totalSeatPriceCounter = this.checkoutData.reservationGroup.seats
            .map(seat => this.seatPricesMap.get(seat.seatId) || 0)
            .reduce((sum, price) => sum + price, 0);
        },
        error: error => {
          console.error('Failed to load Data' + error.error?.message || error?.message);
        },
      });
    }
  }
  onSubmit(personalForm: NgForm, cardForm: NgForm) {
    if (personalForm.valid && cardForm.valid) {
      this.checkoutService.createCheckout(this.checkoutData).subscribe({
        next: () => {
          this.toastr.success('Successfully bought');
          this.router.navigate(['/order']);
        },
        error: error => {
          this.toastr.error('Error in Checkout' + error.error?.message || error.message);
        },
      });
    }
  }

  get totalSeatPrice(): number {
    if (!this.seatPriceArray || this.seatPriceArray.length === 0) {
      return 0;
    }
    return this.seatPriceArray.map(entry => entry.price || 0).reduce((sum, price) => sum + price, 0);
  }

  get seatPriceArray(): { seatId: number; row: number; col: number; price: number }[] {
    if (!this.checkoutData.reservationGroup?.seats) return [];

    return this.checkoutData.reservationGroup.seats.map(seat => ({
      seatId: seat.seatId,
      row: seat.rowNumber,
      col: seat.columnNumber,
      sector: seat.sectorName,
      price: this.seatPricesMap.get(seat.seatId) ?? 0,
    }));
  }
}
