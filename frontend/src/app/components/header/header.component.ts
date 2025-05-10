import { AfterViewInit, Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { UserService } from 'src/app/services/user.service';
import { NavigationEnd, Router } from '@angular/router';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.scss'],
  standalone: false,
})
export class HeaderComponent implements OnInit {
  currentUrl: string;

  constructor(
    public authService: AuthService,
    private toastr: ToastrService,
    public userService: UserService,
    private router: Router
  ) {}

  ngOnInit() {
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.currentUrl = event.url;
        if (this.currentUrl === '/login' || this.currentUrl === '/register') {
          return;
        }
        this.userService.getUserBlocked().subscribe(
          (blocked: boolean) => {
            if (blocked) {
              this.authService.logoutUser();
              this.router.navigate(['/login']);
              this.toastr.error('Your account is blocked. Please contact support.', 'Error', {
                enableHtml: true,
                timeOut: 10000,
              });
            }
          },
          error => {
            console.error('Error fetching user blocked status:', error);
          }
        );
      }
    });
  }
}
