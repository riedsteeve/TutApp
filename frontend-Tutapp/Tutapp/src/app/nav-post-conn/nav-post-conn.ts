import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../auth/auth.service';

@Component({
  selector: 'app-nav-post-conn',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './nav-post-conn.html',
  styleUrl: './nav-post-conn.css',
})
export class NavPostConn {
  private readonly auth = inject(AuthService);

  userMenuOpen = false;

  toggleUserMenu(): void {
    this.userMenuOpen = !this.userMenuOpen;
  }

  logout(): void {
    this.auth.logout();
    this.userMenuOpen = false;
  }
}