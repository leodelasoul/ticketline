import { DatePipe } from '@angular/common';
import { Component, OnInit, ViewChild } from '@angular/core';
import { FormsModule, NgForm, NgModel } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { Observable } from 'rxjs';
import {
  User,
  UserCreateDto,
  UserDetailDto,
  UserListDto,
  UserRegisterResponseDto,
  UserUpdateDto,
} from 'src/app/dtos/user';
import { ConfirmativeMethod, UserCreateEditMode } from 'src/app/enums/user.enum';
import { AuthService } from 'src/app/services/auth.service';
import { UserService } from 'src/app/services/user.service';
import { ErrorFormatterService } from '../../../services/error-formatter.service';
import { parseLocalDate } from '../../shared/pagination/helper.functions';

@Component({
  selector: 'app-user-create-edit',
  templateUrl: './user-create-edit.component.html',
  styleUrl: './user-create-edit.component.scss',
  standalone: false,
})
export class UserCreateEditComponent implements OnInit {
  mode: UserCreateEditMode = UserCreateEditMode.CREATE;
  user$: Observable<User | UserRegisterResponseDto | UserDetailDto> = new Observable<
    User | UserRegisterResponseDto | UserDetailDto
  >();

  user: User = {
    admin: false,
    blocked: false,
    email: '',
    firstName: '',
    lastName: '',
    password: '',
    dateOfBirth: null,
  };
  userId: number | undefined;
  selectedUser: User | undefined;
  passwordRepeat: string = '';
  @ViewChild('passwordRepeatModel') passwordRepeatModel?: NgModel;
  today = new Date().toISOString().split('T')[0];
  isLoading: boolean = false;

  constructor(
    private datePipe: DatePipe,
    private authService: AuthService,
    private userService: UserService,
    private router: Router,
    private route: ActivatedRoute,
    private toastr: ToastrService,
    private errorFormatter: ErrorFormatterService
  ) {}

  get title(): string {
    switch (this.mode) {
      case UserCreateEditMode.CREATE:
        return 'Create User';
      case UserCreateEditMode.EDIT:
        return 'Edit your profile';
      case UserCreateEditMode.DETAIL:
        return 'User Details';
      case UserCreateEditMode.REGISTER:
        return 'Register';
      default:
        return '';
    }
  }
  get isAdminCreateMode(): boolean {
    return this.mode === UserCreateEditMode.CREATE;
  }

  get isEditMode(): boolean {
    return this.mode === UserCreateEditMode.EDIT;
  }

  get isAdminDetailsMode(): boolean {
    return this.mode === UserCreateEditMode.DETAIL;
  }

  get isRegisterMode(): boolean {
    return this.mode === UserCreateEditMode.REGISTER;
  }

  get dateOfBirthInput(): string {
    if (!this.user.dateOfBirth) return '';
    const d = this.user.dateOfBirth;
    return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`;
  }
  set dateOfBirthInput(val: string) {
    this.user.dateOfBirth = val ? new Date(val) : null;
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
    let userId;
    if (this.authService.getUserRole() == 'ADMIN') {
      userId = this.route.snapshot.params.id;
    }
    if (userId == null) {
      userId = this.userId;
    }
    this.userService.getById(userId).subscribe((user: UserDetailDto) => {
      this.user = {
        ...user,
        dateOfBirth: this.parseDateString(user.dateOfBirth),
      };
    });
  }

  private parseDateString(dateString: string): Date {
    // Assumes dd/MM/yyyy
    const [day, month, year] = dateString.split('/');
    return new Date(+year, +month - 1, +day);
  }

  public onSubmit(form: NgForm): void {
    if (this.isRegisterMode && this.user.password !== this.passwordRepeat) {
      // This will show the password mismatch error
      this.passwordRepeatModel.control.markAsDirty();
      return;
    }
    if (form.valid) {
      switch (this.mode) {
        case UserCreateEditMode.CREATE:
          this.user$ = this.userService.createUser({
            ...this.user,
            dateOfBirth: this.datePipe.transform(this.user.dateOfBirth, 'dd/MM/yyyy') || '',
            password: this.generatePassword(),
          } as UserCreateDto);
          break;
        case UserCreateEditMode.EDIT:
          this.user$ = this.userService.update({
            ...this.user,
            password: this.user.password === '' ? null : this.user.password,
            dateOfBirth: this.datePipe.transform(this.user.dateOfBirth, 'dd/MM/yyyy') || '',
          } as UserUpdateDto);
          break;
        case UserCreateEditMode.REGISTER:
          this.user$ = this.userService.createUserVerificationCode({
            ...this.user,
            dateOfBirth: this.datePipe.transform(this.user.dateOfBirth, 'dd/MM/yyyy') || '',
            password: this.user.password,
          } as UserCreateDto);
          break;
        default:
          break;
      }
      this.isLoading = true;
      this.user$?.subscribe({
        next: () => {
          this.isLoading = false;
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
          } else if (this.mode == UserCreateEditMode.EDIT) {
            this.toastr.success(
              `User ${this.user.firstName} ${this.user.lastName} successfully ${this.modeActionFinished}.`,
              'Success',
              {
                enableHtml: true,
                timeOut: 10000,
              }
            );
            this.router.navigate(['/user']);
          }
        },
        error: error => {
          this.isLoading = false;
          const errorMessages = [];
          if (error.status === 400) {
            if (error.error?.errors) {
              for (const field in error.error.errors) {
                // eslint-disable-next-line no-prototype-builtins
                if (error.error.errors.hasOwnProperty(field)) {
                  const formattedField = field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase());
                  errorMessages.push(`<strong>${formattedField}:</strong> ${error.error.errors[field]}`);
                }
              }
            }
            if (error.error?.globalerrors) {
              for (const field in error.error?.globalerrors) {
                // eslint-disable-next-line no-prototype-builtins
                if (error.error.globalerrors.hasOwnProperty(field)) {
                  const formattedField = field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase());
                  errorMessages.push(`<strong>${formattedField}:</strong> ${error.error.globalerrors[field]}`);
                }
              }
            }
            this.toastr.error(`<div class="text-left">${errorMessages.join('<br>')}</div>`, 'Validation Errors', {
              enableHtml: true,
              timeOut: 10000,
              closeButton: true,
            });
          } else {
            this.toastr.error(error.error?.message || error.message || 'An unexpected error occurred', 'Error', {
              enableHtml: true,
              timeOut: 5000,
            });
          }
        },
      });
    }
  }

  dynamicCssClassesForInput(ngModel: NgModel): any {
    return {
      'form-control': true,
      'is-invalid': ngModel.invalid && (ngModel.dirty || ngModel.touched),
    };
  }
  getPasswordMismatchError(): boolean {
    return (
      (this.isRegisterMode || this.isEditMode) &&
      this.user.password !== this.passwordRepeat &&
      this.passwordRepeatModel?.dirty
    );
  }

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      this.mode = data.mode;
      if (this.mode == UserCreateEditMode.EDIT || this.mode == UserCreateEditMode.DETAIL) {
        this.userService.currentUser.asObservable().subscribe({
          next: data => {
            if (data != null) {
              this.userId = data.id;
              this.loadUserData();
            }
          },
        });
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

  deleteUser(user: User) {
    const email = this.authService.getUserEmail();
    this.userService.delete(user.id).subscribe({
      next: () => {
        this.toastr.success(`User ${user.email} successfully deleted.`, 'Success', {
          enableHtml: true,
          timeOut: 10000,
        });
        if (user.email == email) {
          this.authService.logoutUser();
          this.router.navigate(['/']);
        } else {
          this.router.navigate(['/user']);
        }
      },
      error: error => {
        if (error.status == 403) {
          this.toastr.error('Error deleting User. Required Admin Permission');
        } else if (error.status == 404) {
          this.toastr.error('Error deleting User. User not found');
        } else {
          this.toastr.error('Error deleting User. Try again later');
        }
      },
    });
  }

  protected readonly ConfirmativeMethod = ConfirmativeMethod;
}
