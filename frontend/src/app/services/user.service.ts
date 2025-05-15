import { Injectable } from '@angular/core';

import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { Globals } from '../global/globals';
import { AuthService } from './auth.service';
import { UserCreateDto, UserDetailDto, UserRegisterDto } from '../dtos/user';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private userBaseUri: string = this.globals.backendUri + '/user';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
    private authService: AuthService
  ) {}

  getUserBlocked(): Observable<boolean> {
    return this.httpClient.get<boolean>(this.userBaseUri + '/blocked?email=' + localStorage.getItem('userEmail'));
  }

  getById(id: number): Observable<UserDetailDto> {
    return this.httpClient.get<UserDetailDto>(`${this.userBaseUri}/${id}`);
  }

  getByEmail(email: string): Observable<UserDetailDto> {
    return this.httpClient.get<UserDetailDto>(`${this.userBaseUri}/find?email=${email}`);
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
}
