import { Injectable } from '@angular/core';
import { CanActivate, CanDeactivate, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { LoginComponent } from 'src/app/components/login/login.component';
import { AuthService } from 'src/app/services/auth.service';

@Injectable({
  providedIn: 'root',
})
export class PreventLoginAccessGuard implements CanActivate{
    constructor(private authService: AuthService, private router: Router) {}
    canActivate(): boolean {
        if (this.authService.isLoggedIn()) {
        this.router.navigate(['/']); 
        return false;
        }
        return true;
    }
}