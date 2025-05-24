import { Injectable } from '@angular/core';

import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { BehaviorSubject, Observable, Subject } from 'rxjs';
import { Globals } from '../global/globals';
import { AuthService } from './auth.service';
import { User, UserCreateDto, UserDetailDto, UserListDto, UserRegisterDto } from '../dtos/user';
import { PaginatedResponse } from '../dtos/pagination';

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
  blockUser(email: string): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/block/${email}`, {});
  }

  createtUserVerificationCode(user: UserCreateDto): Observable<UserRegisterDto> {
    return this.httpClient.post<UserRegisterDto>(this.userBaseUri + '/verificationCode', user);
  }

  createUser(user: UserCreateDto): Observable<UserRegisterDto> {
    return this.httpClient.post<UserRegisterDto>(this.userBaseUri, user);
  }

  update(user: UserDetailDto): Observable<UserDetailDto> {
    return this.httpClient.put<UserDetailDto>(`${this.userBaseUri}`, user, {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
    });
  }

  delete(email: string): Observable<UserDetailDto> {
    return this.httpClient.delete<UserDetailDto>(`${this.userBaseUri}/delete/${email}`, {});
  }
}
