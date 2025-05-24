import { AfterViewInit, Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { UserService } from 'src/app/services/user.service';
import { NavigationEnd, Router } from '@angular/router';
import { User, UserDetailDto } from 'src/app/dtos/user';
import { EMPTY, filter, switchMap } from 'rxjs';
import { tap } from 'lodash';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.scss'],
  standalone: false,
})
export class HeaderComponent implements OnInit {
  currentUser: UserDetailDto;

  constructor(
    public authService: AuthService,
    private toastr: ToastrService,
    public userService: UserService,
    private router: Router
  ) {}

  ngOnInit() {
    this.router.events
      .pipe(
        filter(event => event instanceof NavigationEnd),
        filter(() => !['/login', '/register', '/verification-success'].includes(this.router.url))
      )
      .subscribe(() => {
        this.userService
          .getUserBlocked()
          .pipe(
            switchMap(blocked => {
              if (blocked) {
                this.authService.logoutUser();
                this.router.navigate(['/login']);
                this.toastr.error('Your account is blocked. Please contact support.', 'Error', {
                  enableHtml: true,
                  timeOut: 10000,
                });
                return EMPTY;
              }
              return this.authService.isLoggedIn()
                ? this.userService.getByEmail(localStorage.getItem('userEmail'))
                : EMPTY;
            })
          )
          .subscribe({
            next: user => (this.currentUser = user),
            error: () => {
              this.authService.logoutUser();
              this.router.navigate(['/login']);
              this.toastr.error('You have been logged out', 'Error', {
                enableHtml: true,
                timeOut: 10000,
              });
            },
          });
      });
  }
  reload(event: MouseEvent, path: string): void {
    this.router.navigate([path]).then(() => {
      window.location.reload();
    });
  }
}
