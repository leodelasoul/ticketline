import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CheckoutService } from '../../services/checkout.service';
import { CheckoutExistingDataDto } from '../../dtos/checkout';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-checkout',
  templateUrl: './checkout.component.html',
  imports: [FormsModule],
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
    phone: '',
    cardName: '',
    cardEmail: '',
    cardNumber: '',
    expiry: '',
    cvc: '',
  };

  constructor(
    private checkoutService: CheckoutService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    const email = this.authService.getUserEmail();
    this.checkoutService.getExistingCheckoutData(email).subscribe({
      next: (data: CheckoutExistingDataDto) => {
        this.checkoutData.firstName = data.firstName;
        this.checkoutData.lastName = data.lastName;
        this.checkoutData.email = data.email;
      },
      error: err => {
        console.error('Error loading checkout data', err);
      },
    });
  }
}
