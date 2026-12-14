import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthResponse, LoginRequest, RefreshTokenRequest, RegisterRequest } from '../models/bank.model';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private readonly API_URL = 'http://localhost:8080/api/v1/auth';
  private readonly Storage_key = 'vaultledger_auth';

  currentUser = signal<AuthResponse | null>(this.loadFromStorage());

  isAuthenticated = computed(() => this.currentUser() !== null);
  isAdmin = computed(() => this.currentUser()?.role === 'ADMIN');
  isAuditorOrAdmin = computed(() => {
    const role = this.currentUser()?.role;
    return role === 'ADMIN' || role === 'AUDITOR';
  });

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/login`, request).pipe(
      tap((response) => this.saveSession(response))
    );
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/register`, request).pipe(
      tap((response) => this.saveSession(response))
    );
  }

  refreshToken(): Observable<AuthResponse> {
    const refreshToken = this.currentUser()?.refreshToken ?? '';
    const body: RefreshTokenRequest = { refreshToken };
    return this.http.post<AuthResponse>(`${this.API_URL}/refresh`, body).pipe(
      tap((response) => this.saveSession(response))
    );
  }

  logout(): void {
    this.http.post(`${this.API_URL}/logout`, {}, { responseType: 'text' }).subscribe({
      complete: () => this.clearSession(),
      error: () => this.clearSession(),
    });
  }

  getAccessToken(): string | null {
    return this.currentUser()?.token ?? null;
  }

  private loadFromStorage(): AuthResponse | null {
    if (typeof window === 'undefined') return null;
    const raw = localStorage.getItem(this.Storage_key);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as AuthResponse;
    } catch {
      return null;
    }
  }

  private saveSession(response: AuthResponse): void {
    if (typeof window !== 'undefined') {
      localStorage.setItem(this.Storage_key, JSON.stringify(response));
    }
    this.currentUser.set(response);
  }

  clearSession(): void {
    if (typeof window !== 'undefined') {
      localStorage.removeItem(this.Storage_key);
    }
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }
}
