import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { ApiResponse } from '../models/api.model';
import { AuthTokenResponse, CurrentUser, LoginRequest } from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private static readonly TOKEN_KEY = 'inventory_flash_sale_token';
  private static readonly USER_KEY = 'inventory_flash_sale_user';

  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly tokenState = signal<string | null>(localStorage.getItem(AuthService.TOKEN_KEY));
  private readonly userState = signal<CurrentUser | null>(this.restoreUser());

  readonly token = this.tokenState.asReadonly();
  readonly user = this.userState.asReadonly();

  login(payload: LoginRequest): Observable<ApiResponse<AuthTokenResponse>> {
    return this.http.post<ApiResponse<AuthTokenResponse>>('/api/auth/login', payload).pipe(
      tap((response) => {
        const user: CurrentUser = {
          userId: response.data.userId,
          username: response.data.username
        };
        this.setSession(response.data.token, user);
      })
    );
  }

  logout(): void {
    this.tokenState.set(null);
    this.userState.set(null);
    localStorage.removeItem(AuthService.TOKEN_KEY);
    localStorage.removeItem(AuthService.USER_KEY);
    void this.router.navigate(['/login']);
  }

  isAuthenticated(): boolean {
    return Boolean(this.tokenState());
  }

  private setSession(token: string, user: CurrentUser): void {
    this.tokenState.set(token);
    this.userState.set(user);
    localStorage.setItem(AuthService.TOKEN_KEY, token);
    localStorage.setItem(AuthService.USER_KEY, JSON.stringify(user));
  }

  private restoreUser(): CurrentUser | null {
    const rawValue = localStorage.getItem(AuthService.USER_KEY);
    return rawValue ? JSON.parse(rawValue) as CurrentUser : null;
  }
}

