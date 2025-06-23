import { Component } from '@angular/core';
import { NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrl: './reset-password.component.scss',
  standalone: false,
})
export class ResetPasswordComponent {
  email: string = '';

  constructor(
    private userService: UserService,
    private toastr: ToastrService,
    private route: Router
  ) {}

  public onSubmit(form: NgForm): void {
    this.userService.passwordReset(this.email).subscribe({
      next: () => {
        form.reset();
        this.toastr.success('A password reset link has been sent to your email.', 'Success');
        this.route.navigate(['/login']);
      },
      error: error => {
        console.error('Error sending password reset link:', error);
      },
    });
  }
}
