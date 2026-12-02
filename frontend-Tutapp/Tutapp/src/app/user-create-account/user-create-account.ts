import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService, messageErreur } from '../auth/auth.service';

function memeMdp(form: AbstractControl): ValidationErrors | null {
  return form.get('mdp')?.value === form.get('confirmMdp')?.value ? null : { mdpDifferents: true };
}

@Component({
  selector: 'app-user-create-account',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './user-create-account.html',
  styleUrl: './user-create-account.css',
})
export class UserCreateAccount {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  isLoading = signal(false);
  erreur = signal('');

  createAccountForm = new FormGroup({
    nom: new FormControl('', { nonNullable: true, validators: Validators.required }),
    prenom: new FormControl('', { nonNullable: true, validators: Validators.required }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email],
    }),
    mdp: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(8), Validators.maxLength(72)],
    }),
    confirmMdp: new FormControl('', { nonNullable: true, validators: Validators.required }),
    username: new FormControl('', { nonNullable: true, validators: Validators.required }),
  }, { validators: memeMdp });

  onSubmit() {
    if (this.createAccountForm.invalid || this.isLoading()) return;

    this.isLoading.set(true);
    this.erreur.set('');
    const { confirmMdp, ...user } = this.createAccountForm.getRawValue();

    this.auth.register(user).subscribe({
      next: () => this.connecter(user.email, user.mdp),
      error: (err) => {
        this.erreur.set(messageErreur(err));
        this.isLoading.set(false);
      },
    });
  }

  // Le compte est créé : on connecte directement l'utilisateur
  private connecter(email: string, mdp: string) {
    this.auth.login(email, mdp).subscribe({
      next: () => this.router.navigateByUrl('/acceuil'),
      error: () => this.router.navigateByUrl('/login'),
    });
  }
}
