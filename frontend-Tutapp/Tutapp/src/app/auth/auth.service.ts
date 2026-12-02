import { isPlatformBrowser } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { computed, inject, Injectable, PLATFORM_ID, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_URL } from './api.config';

export interface CreateUser {
  nom: string;
  prenom: string;
  username: string;
  email: string;
  mdp: string;
}

export interface User {
  id: string;
  nom: string;
  prenom: string;
  username: string;
  email: string;
  role: 'USER' | 'ADMIN';
}

const TOKEN_KEY = 'tutapp_token';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  // localStorage n'existe pas côté serveur (SSR)
  private readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));

  private readonly tokenSignal = signal<string | null>(
    this.isBrowser ? localStorage.getItem(TOKEN_KEY) : null,
  );
  readonly token = this.tokenSignal.asReadonly();
  readonly isLoggedIn = computed(() => this.tokenSignal() !== null);

  register(user: CreateUser): Observable<User> {
    return this.http.post<User>(`${API_URL}/api/users`, user);
  }

  login(email: string, password: string): Observable<{ token: string }> {
    return this.http
      .post<{ token: string }>(`${API_URL}/auth/login`, { email, password })
      .pipe(tap(({ token }) => this.setToken(token)));
  }

  logout(): void {
    this.setToken(null);
  }

  private setToken(token: string | null): void {
    this.tokenSignal.set(token);
    if (!this.isBrowser) return;
    if (token) {
      localStorage.setItem(TOKEN_KEY, token);
    } else {
      localStorage.removeItem(TOKEN_KEY);
    }
  }
}

// Transforme une erreur de l'API en message lisible
export function messageErreur(err: unknown): string {
  if (!(err instanceof HttpErrorResponse)) return 'Une erreur est survenue.';
  if (err.status === 0) return 'Le serveur est injoignable. Réessayez plus tard.';

  // Les erreurs de login sont du texte brut, les autres du JSON
  const body = err.error?.text ?? err.error;
  if (typeof body === 'string' && err.status < 500) return body || 'Une erreur est survenue.';

  if (body?.erreurs) {
    return Object.entries(body.erreurs)
      .map(([champ, message]) => `${champ} : ${message}`)
      .join(' · ');
  }
  return err.status < 500 && body?.message ? body.message : 'Une erreur est survenue.';
}
