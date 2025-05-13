import { DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm, NgModel } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { Observable } from 'rxjs';
import { User, UserCreateDto, UserDetailDto, UserRegisterDto } from 'src/app/dtos/user';
import { UserCreateEditMode } from 'src/app/enums/user.enum';
import { AuthService } from 'src/app/services/auth.service';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-user-create-edit',
  templateUrl: './user-create-edit.component.html',
  styleUrl: './user-create-edit.component.scss',
  standalone: false,
})
export class UserCreateEditComponent implements OnInit {
  mode: UserCreateEditMode = UserCreateEditMode.CREATE;
  user$: Observable<User | UserRegisterDto | UserDetailDto> = new Observable<User | UserRegisterDto | UserDetailDto>();
  user: User = {
    admin: false,
    blocked: false,
    email: '',
    firstName: '',
    lastName: '',
    password: '',
    dateOfBirth: '',
  };

  constructor(
    private datePipe: DatePipe,
    public authService: AuthService,
    private userService: UserService,
    private router: Router,
    private route: ActivatedRoute,
    private toastr: ToastrService
  ) {}

  get title(): string {
    switch (this.mode) {
      case UserCreateEditMode.CREATE:
        return 'Create User';
      case UserCreateEditMode.EDIT:
        return 'Edit User';
      case UserCreateEditMode.DETAIL:
        return 'User Details';
      case UserCreateEditMode.REGISTER:
        return 'Register';
      default:
        return '';
    }
  }

  get isEditMode(): boolean {
    return this.mode === UserCreateEditMode.EDIT;
  }

  get isRegisterMode(): boolean {
    return this.mode === UserCreateEditMode.REGISTER;
  }

  private get modeActionFinished(): string {
    switch (this.mode) {
      case UserCreateEditMode.CREATE:
        return 'created';
      case UserCreateEditMode.EDIT:
        return 'updated';
      case UserCreateEditMode.REGISTER:
        return 'registered';
      default:
        return '?';
    }
  }

  private loadUserData(): void {
    const userId = this.route.snapshot.params.id;
    this.userService.getById(userId).subscribe((user: UserDetailDto) => {
      this.user = {
        id: user.id,
        admin: user.admin,
        blocked: user.blocked,
        email: user.email,
        firstName: user.firstName,
        lastName: user.lastName,
        dateOfBirth: user.dateOfBirth,
      };
    });
  }
  public onSubmit(form: NgForm): void {
    this.user.dateOfBirth = this.datePipe.transform(this.user.dateOfBirth, 'dd/MM/yyyy') || '';
    switch (this.mode) {
      case UserCreateEditMode.CREATE:
        this.user$ = this.userService.createtUserVerificationCode({
          ...this.user,
          password: this.generatePassword(),
        } as UserCreateDto);
        break;
      case UserCreateEditMode.EDIT:
        this.user$ = this.userService.update({
          ...this.user,
        } as UserDetailDto);
        break;
      case UserCreateEditMode.REGISTER:
        this.user$ = this.userService.createtUserVerificationCode({
          ...this.user,
          password: this.user.password,
        } as UserCreateDto);
        break;
      default:
        break;
    }

    this.user$?.subscribe({
      next: () => {
        if (this.mode == UserCreateEditMode.REGISTER) {
          this.router.navigate(['/login']);
          this.toastr.success(
            'Your account has been temporarly ' + this.modeActionFinished + ', please check your provided email',
            'Success',
            {
              enableHtml: true,
              timeOut: 10000,
            }
          );
        } else {
          this.toastr.success(
            `User ${this.user.firstName} ${this.user.lastName} successfully ${this.modeActionFinished}.`
          );
        }
        this.router.navigate(['/user']);
      },
      error: error => {
        this.toastr.error(error, 'Error', {
          enableHtml: true,
          timeOut: 5000,
        });
      },
    });
  }

  public dynamicCssClassesForInput(input: NgModel): any {
    return {
      'is-invalid': !input.valid && !input.pristine,
    };
  }

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      this.mode = data.mode;
      if (this.mode == UserCreateEditMode.EDIT || this.mode == UserCreateEditMode.DETAIL) {
        //this.loadUserData();
      }
    });
  }

  private generatePassword() {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    let password = '';

    for (let i = 0; i < 10; i++) {
      password += chars[Math.floor(Math.random() * chars.length)];
    }

    return password;
  }
}
