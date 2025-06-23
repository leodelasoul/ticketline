import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { UserVerificationType } from '../../enums/user.enum';

@Component({
  selector: 'app-verification-success',
  templateUrl: './verification-success.component.html',
  styleUrl: './verification-success.component.scss',
  standalone: false,
})
export class VerificationSuccessComponent implements OnInit {
  verificationType?: UserVerificationType;
  message = '';

  constructor(private route: ActivatedRoute) {}

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      this.verificationType = params['action'] as UserVerificationType;
      this.setMessage();
    });
  }

  private setMessage() {
    switch (this.verificationType) {
      case UserVerificationType.REGISTER:
        this.message = 'Your account has been successfully created!';
        break;
      case UserVerificationType.PASSWORD_RESET:
        this.message = 'Your password has been reset successfully!';
        break;
      default:
        this.message = 'Verification successful!';
    }
  }

  get title(): string {
    return 'Verification Successful';
  }

  get content(): string {
    return this.message;
  }

  get isPasswordReset(): boolean {
    return this.verificationType === UserVerificationType.PASSWORD_RESET;
  }
}
