import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { OrderService } from '../../services/order.service';
import { ToastrService } from 'ngx-toastr';
import { Router } from '@angular/router';
import { ReservationInfoDto } from '../../dtos/reservation';
import { CommonModule } from '@angular/common';
import { SeatWithPerformanceAndStatus } from '../../dtos/stage-with-seats-status';
import { handleError } from '../shared/pagination/helper.functions';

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
    reservationInfo: null as ReservationInfoDto | null,
    isSingleTicket: false,
    singleSeatId: '',
  };
  paydata = {
    cardName: '',
    cardNumber: '',
    expiryDay: '',
    expiryMonth: '',
    expiryDate: '',
    cvc: '',
  };

  error = false;
  seatPricesMap: Map<number, number> = new Map<number, number>();
  totalSeatPriceCounter: number = 0;
  eventName: string = '';
  purchaseSeats: SeatWithPerformanceAndStatus[];
  purchasePerformanceId: number;
  directPurchaseBool: boolean;

  days: string[] = [];
  months: string[] = [];

  constructor(
    private checkoutService: OrderService,
    private toastr: ToastrService,
    private router: Router
  ) {}

  ngOnInit() {
    for (let i = 1; i <= 31; i++) {
      this.days.push(i < 10 ? '0' + i : String(i));
    }
    for (let i = 1; i <= 12; i++) {
      this.months.push(i < 10 ? '0' + i : String(i));
    }
    const state = this.getRouterState();

    if (this.isDirectPurchase(state)) {
      this.handleDirectPurchase(state);
    } else {
      this.handleReservationState(state);
    }

    if (this.checkoutData.reservationInfo) {
      this.loadSeatPrices();
    }
  }
  onSubmit(personalForm: NgForm, cardForm: NgForm) {
    this.paydata.expiryDate = `${this.paydata.expiryDay}/${this.paydata.expiryMonth}`;
    if (!this.validateCardDetails()) {
      return;
    }
    if (personalForm.valid && cardForm.valid) {
      const isSingle = this.checkoutData.isSingleTicket && this.checkoutData.singleSeatId;
      const call$ = isSingle
        ? this.checkoutService.createCheckoutFromSingleReservation(this.checkoutData)
        : this.checkoutService.createCheckoutFromReservation(this.checkoutData);
      call$.subscribe({
        next: () => {
          this.toastr.success('Successfully bought');
          this.router.navigate(['/order']);
          console.log('Bought successfully');
        },
        error: error => {
          handleError(error, this.toastr);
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

  get seatPriceArray(): { seatId: number; row: number; col: number; price: number; type: string }[] {
    if (!this.checkoutData.reservationInfo?.seats) return [];

    return this.checkoutData.reservationInfo.seats
      .map(seat => ({
        seatId: seat.seatId,
        row: seat.rowNumber,
        col: seat.columnNumber,
        sector: seat.sectorName,
        price: this.seatPricesMap.get(seat.seatId) ?? 0,
        type: seat.seatType,
      }))
      .sort((a, b) => {
        if (a.sector < b.sector) return -1;
        if (a.sector > b.sector) return 1;
        if (a.row !== b.row) return a.row - b.row;
        return a.col - b.col;
      });
  }

  private validateCardDetails(): boolean {
    if (this.paydata.cardName.length > 40) {
      this.toastr.error('Card owner name is too long. Please enter a shorter name.', 'Invalid Name');
      return;
    }

    if (!/^\d{13,19}$/.test(this.paydata.cardNumber.replace(/\s+/g, ''))) {
      this.toastr.error(
        'The card number you entered is invalid. Please check the number and try again.',
        'Invalid Card Number'
      );
      return;
    }

    if (!/^\d{3}$/.test(this.paydata.cvc)) {
      this.toastr.error('CVC must be exactly 3 digits.', 'Invalid CVC');
      return;
    }
    return true;
  }

  private getRouterState(): any {
    const nav = this.router.getCurrentNavigation();
    return nav?.extras?.state || history.state;
  }

  private isDirectPurchase(state: any): boolean {
    return !!state.stateData;
  }

  private handleDirectPurchase(state: any): void {
    const { performanceId, reservationNumber, seats } = state.stateData;

    this.checkoutData.reservationInfo = { performanceId, reservationNumber, seats };
    this.purchasePerformanceId = performanceId;
    this.purchaseSeats = seats;
    this.directPurchaseBool = true;
  }

  private handleReservationState(state: any): void {
    this.checkoutData.reservationInfo = state.reservationInfo ?? null;
    this.checkoutData.isSingleTicket = state.isSingleTicket ?? false;
    this.checkoutData.singleSeatId = state.singleTicketId ?? '';
    this.eventName = state.eventName;

    if (
      this.checkoutData.isSingleTicket &&
      this.checkoutData.singleSeatId &&
      this.checkoutData.reservationInfo?.seats
    ) {
      const seatId = Number(this.checkoutData.singleSeatId);
      this.checkoutData.reservationInfo = {
        ...this.checkoutData.reservationInfo,
        seats: this.checkoutData.reservationInfo.seats.filter(s => s.seatId === seatId),
      };
    }
  }

  private loadSeatPrices(): void {
    this.checkoutService.getPriceForSeats(this.checkoutData.reservationInfo!).subscribe({
      next: prices => {
        this.seatPricesMap = prices;
        this.totalSeatPriceCounter = this.calculateTotalPrice(this.checkoutData.reservationInfo!.seats);
        console.log('Loaded Price successfully');
      },
      error: error => {
        console.error('Failed to load Data', error.error?.message || error?.message);
      },
    });
  }

  private calculateTotalPrice(seats: { seatId: number }[]): number {
    return seats.map(seat => this.seatPricesMap.get(seat.seatId) || 0).reduce((sum, price) => sum + price, 0);
  }
}
