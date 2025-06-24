import { Injectable } from '@angular/core';

import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { BehaviorSubject, Observable, Subject, tap } from 'rxjs';
import { Globals } from '../global/globals';
import { AuthService } from './auth.service';
import { User, UserCreateDto, UserDetailDto, UserListDto, UserRegisterResponseDto, UserUpdateDto } from '../dtos/user';
import { PaginatedResponse } from '../dtos/pagination';
import { UserVerificationType } from '../enums/user.enum';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private userBaseUri: string = this.globals.backendUri + '/user';
  public currentUser = new BehaviorSubject<User | null>(null);

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
    private authService: AuthService
  ) {
    if (this.authService.isLoggedIn()) {
      this.getByEmail(localStorage.getItem('userEmail')).subscribe(dto => {
        const user = { ...dto, dateOfBirth: new Date(dto.dateOfBirth) };
        this.currentUser.next(user);
      });
    }
  }

  getUserBlocked(): Observable<boolean> {
    return this.httpClient.get<boolean>(this.userBaseUri + '/blocked?email=' + localStorage.getItem('userEmail'));
  }

  getById(id: number): Observable<UserDetailDto> {
    return this.httpClient.get<UserDetailDto>(`${this.userBaseUri}/${id}`);
  }

  getByEmail(email: string): Observable<UserDetailDto> {
    return this.httpClient.get<UserDetailDto>(`${this.userBaseUri}/find?email=${email}`);
  }

  getAll(page: number = 0, size: number = 10): Observable<PaginatedResponse<UserListDto>> {
    return this.httpClient.get<PaginatedResponse<UserListDto>>(`${this.userBaseUri}?page=${page}`);
  }

  search(page: number = 0, searchParams: any): Observable<PaginatedResponse<UserListDto>> {
    let params = new HttpParams();

    if (searchParams.fullName) {
      params = params.set('fullName', searchParams.fullName);
    }
    if (searchParams.dateOfBirthAfter) {
      params = params.set('dateOfBirthAfter', searchParams.dateOfBirthAfter);
    }
    if (searchParams.email) {
      params = params.set('email', searchParams.email);
    }
    if (searchParams.admin) {
      params = params.set('admin', searchParams.admin);
    }
    if (searchParams.blocked) {
      params = params.set('blocked', searchParams.blocked);
    }
    return this.httpClient.get<PaginatedResponse<UserListDto>>(this.userBaseUri + '/search' + `?page=${page}`, {
      params,
    });
  }

  unblockUser(id: number): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/unblock/${id}`, {});
  }
  blockUser(id: number): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/block/${id}`, {});
  }

  createUserVerificationCode(user: UserCreateDto): Observable<UserRegisterResponseDto> {
    return this.httpClient.post<UserRegisterResponseDto>(this.userBaseUri + '/verificationCode', user);
  }

  createUser(user: UserCreateDto): Observable<UserRegisterResponseDto> {
    return this.httpClient.post<UserRegisterResponseDto>(this.userBaseUri, user);
  }

  update(user: UserUpdateDto): Observable<UserDetailDto> {
    const currentUser$ = this.currentUser.asObservable();

    return this.httpClient
      .put<UserUpdateDto>(`${this.userBaseUri}/${user.id}`, user, {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      })
      .pipe(
        tap(updatedUser => this.currentUser.next({ ...updatedUser, dateOfBirth: new Date(updatedUser.dateOfBirth) }))
      );
  }

  delete(id: number): Observable<UserDetailDto> {
    return this.httpClient.delete<UserDetailDto>(`${this.userBaseUri}/${id}`, {});
  }

  passwordReset(email: string): Observable<UserVerificationType> {
    return this.httpClient.post<UserVerificationType>(`${this.userBaseUri}/passwordReset` + `?email=${email}`, {});
  }
}
