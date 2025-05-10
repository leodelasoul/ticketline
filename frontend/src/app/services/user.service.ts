import { Injectable } from '@angular/core';

import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { AuthService } from './auth.service';
import { UserDetailDto } from '../dtos/user';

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
    return this.httpClient.get<UserDetailDto>(`${this.userBaseUri}?email=${email}`);
  }
}
