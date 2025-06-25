import { C } from '@angular/common/common_module.d-Qx8B6pmN';
import { Component, OnInit } from '@angular/core';
import { ToastrService } from 'ngx-toastr';
import { debounceTime, Subject } from 'rxjs';
import { PaginatedResponse, Pagination } from 'src/app/dtos/pagination';
import { UserDetailDto, UserListDto } from 'src/app/dtos/user';
import { ConfirmativeMethod } from 'src/app/enums/user.enum';
import { UserService } from 'src/app/services/user.service';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-user',
  templateUrl: './user.component.html',
  styleUrl: './user.component.scss',
  standalone: false,
})
export class UserComponent implements OnInit {
  users: UserListDto[];
  selectedUser: UserListDto;
  pagination: Pagination = {
    page: 1,
    size: 50,
    totalItems: 0,
    totalPages: 0,
  };
  searchParams = {
    fullName: '',
    email: '',
    blocked: undefined,
    admin: undefined,
    dateOfBirthAfter: undefined,
  };
  searchChangedObservable = new Subject<void>();
  ConfirmativeMethod = ConfirmativeMethod;
  whichConfirmativeMethod: ConfirmativeMethod;
  currentUser$ = this.userService.currentUser;

  constructor(
    private userService: UserService,
    private toastr: ToastrService,
    private authService: AuthService,
    private router: Router
  ) {}

  get userCount(): string {
    return 'Showing ' + this.pagination.page * this.pagination.size + ' of ' + this.pagination.totalItems + ' users';
  }

  get confirmativeMethod() {
    switch (this.whichConfirmativeMethod) {
      case ConfirmativeMethod.BLOCK:
        return this.blockUser(this.selectedUser);
      case ConfirmativeMethod.UNBLOCK:
        return this.unBlockUser(this.selectedUser);
      case ConfirmativeMethod.DELETE:
        return this.deleteUser(this.selectedUser);
      case ConfirmativeMethod.PASSWORD_RESET:
        return this.resetPassword(this.selectedUser);
      default:
        return null;
    }
  }

  loadUsers(): void {
    const springPage = Math.max(this.pagination.page - 1, 0);
    this.userService.search(springPage, this.searchParams).subscribe({
      next: (response: PaginatedResponse<UserListDto>) => {
        this.users = response.content;
        this.pagination = {
          page: response.pageable.pageNumber + 1,
          size: response.pageable.pageSize,
          totalItems: response.totalElements,
          totalPages: response.totalPages,
        };
      },
      error: error => {
        console.error('Error loading users:', error);
      },
    });
  }

  ngOnInit(): void {
    this.loadUsers();
    this.searchChangedObservable.pipe(debounceTime(300)).subscribe({
      next: () => {
        this.loadUsers();
      },
    });
  }

  public clearFilter() {
    this.searchParams = {
      fullName: '',
      email: '',
      blocked: undefined,
      admin: undefined,
      dateOfBirthAfter: undefined,
    };
    this.searchChangedObservable.next();
  }

  isSameUser(user: UserListDto): boolean {
    let isSame = false;
    this.currentUser$
      .subscribe(currentUser => {
        isSame = currentUser?.id === user.id;
      })
      .unsubscribe();
    return isSame;
  }

  onPageChange(page: number): void {
    this.pagination.page = page;
    this.loadUsers();
  }

  searchChanged() {
    this.searchChangedObservable.next();
  }

  resetPassword(user: UserListDto) {
    this.userService.passwordReset(user.email).subscribe({
      next: () => {
        this.toastr.success(`Password reset link sent to ${user.email}.`, 'Success', {
          enableHtml: true,
          timeOut: 10000,
        });
      },
      error: error => {
        console.error('Error sending password reset link:', error);
        this.toastr.error('Error sending password reset link. Try again later.', 'Error', {
          enableHtml: true,
          timeOut: 10000,
        });
      },
    });
  }

  unBlockUser(user: UserListDto) {
    this.userService.unblockUser(user.id).subscribe({
      next: () => {
        this.toastr.success(`User ${user.fullName} successfully unblocked.`, 'Success', {
          enableHtml: true,
          timeOut: 10000,
        });
        this.loadUsers();
      },
      error: error => {
        console.error('Error unblocking user:', error);
      },
    });
  }

  blockUser(user: UserListDto) {
    this.userService.blockUser(user.id).subscribe({
      next: () => {
        this.toastr.success(`User ${user.fullName} successfully blocked.`, 'Success', {
          enableHtml: true,
          timeOut: 10000,
        });
        this.loadUsers();
      },
      error: error => {
        console.error('Error block user:', error);
      },
    });
  }

  deleteUser(user: UserListDto) {
    const email = this.authService.getUserEmail();
    this.userService.delete(user.id).subscribe({
      next: () => {
        this.toastr.success(`User ${user.fullName} successfully deleted.`, 'Success', {
          enableHtml: true,
          timeOut: 10000,
        });
        if (user.email == email) {
          this.authService.logoutUser();
          this.router.navigate(['/']);
        } else {
          this.loadUsers();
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
}
