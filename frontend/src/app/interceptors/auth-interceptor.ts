import { Injectable } from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { AuthService } from '../services/auth.service';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(
    private authService: AuthService,
    private globals: Globals
  ) {}

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const publicEndpoints = [
      this.globals.backendUri + '/api/v1/user/authentication',
      this.globals.backendUri + '/api/v1/user/verificationCode',
    ];

    const isPublicEndpoint = publicEndpoints.some(url => req.url.includes(url));

    if (isPublicEndpoint) {
      return next.handle(req);
    }

    const token = this.authService.getToken();
    if (token) {

      //Hey I added this as before it would prefix the Bearer token with an additional "Bearer"
      //maybe there is a better way, storing the token with Bearer in it seems bad
      const formattedToken = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
      const authReq = req.clone({
        headers: req.headers.set('Authorization', `${formattedToken}`),
      });
      return next.handle(authReq);
    }

    return next.handle(req);
  }
}
