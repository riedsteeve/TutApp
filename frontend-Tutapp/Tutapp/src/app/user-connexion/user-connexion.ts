import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService, messageErreur } from '../auth/auth.service';

@Component({
  selector: 'app-user-connexion',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './user-connexion.html',
  styleUrl: './user-connexion.css',
})
export class UserConnexion {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  isLoading = signal(false);
  erreur = signal('');

  loginForm = new FormGroup({
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email],
    }),
    password: new FormControl('', { nonNullable: true, validators: Validators.required }),
  });

  onSubmit() {
    if (this.loginForm.invalid || this.isLoading()) return;

    this.isLoading.set(true);
    this.erreur.set('');
    const { email, password } = this.loginForm.getRawValue();

    this.auth.login(email, password).subscribe({
      next: () => this.router.navigateByUrl('/acceuil'),
      error: (err) => {
        this.erreur.set(messageErreur(err));
        this.isLoading.set(false);
      },
    });
  }
}
