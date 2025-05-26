import { Injectable, Injector } from '@angular/core';
import { AuthRequest } from '../dtos/auth-request';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { take, tap } from 'rxjs/operators';
import { jwtDecode } from 'jwt-decode';
import { Globals } from '../global/globals';
import { User } from '../dtos/user';
import { UserService } from './user.service';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private authBaseUri: string = this.globals.backendUri + '/authentication';
  public loggedInUser: User;

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
    private injector: Injector
  ) {}

  /**
   * Login in the user. If it was successful, a valid JWT token will be stored
   *
   * @param authRequest User data
   */
  loginUser(authRequest: AuthRequest): Observable<string> {
    return (
      this.httpClient
        .post(this.authBaseUri, authRequest, { responseType: 'text' })
        //.pipe(tap((authResponse: string) => this.setToken(authResponse)));
        .pipe(
          tap((authResponse: string) => {
            this.setToken(authResponse);
            localStorage.setItem('userEmail', authRequest.email);
            const userService = this.injector.get(UserService);
            userService
              .getByEmail(authRequest.email)
              .pipe(take(1))
              .subscribe(dto => {
                const u: User = { ...dto, dateOfBirth: new Date(dto.dateOfBirth) };
                userService.currentUser.next(u);
              });
          })
        )
    );
  }

  /**
   * Check if a valid JWT token is saved in the localStorage
   */
  isLoggedIn() {
    return !!this.getToken() && this.getTokenExpirationDate(this.getToken()).valueOf() > new Date().valueOf();
  }

  logoutUser() {
    console.log('Logout');
    localStorage.removeItem('authToken');
    localStorage.removeItem('userEmail');
    this.injector.get(UserService).currentUser.next(null);
  }

  getToken() {
    return localStorage.getItem('authToken');
  }

  /**
   * Returns the user role based on the current token
   */
  getUserRole() {
    if (this.getToken() != null) {
      const decoded: any = jwtDecode(this.getToken());
      const authInfo: string[] = decoded.rol;
      if (authInfo.includes('ROLE_ADMIN')) {
        return 'ADMIN';
      } else if (authInfo.includes('ROLE_USER')) {
        return 'USER';
      }
    }
    return 'UNDEFINED';
  }

  /**
   * Returns the user email based on the current token
   */
  getUserEmail() {
    if (this.getToken() != null) {
      const decoded: any = jwtDecode(this.getToken());
      return decoded.sub;
    }
    return 'UNDEFINED';
  }

  private setToken(authResponse: string) {
    localStorage.setItem('authToken', authResponse);
  }

  private getTokenExpirationDate(token: string): Date {
    const decoded: any = jwtDecode(token);
    if (decoded.exp === undefined) {
      return null;
    }

    const date = new Date(0);
    date.setUTCSeconds(decoded.exp);
    return date;
  }
}
