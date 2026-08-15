import { Component, ViewChild } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatDividerModule } from '@angular/material/divider';
import { MatSidenav } from '@angular/material/sidenav';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, MatToolbarModule, MatButtonModule, MatIconModule, MatMenuModule, MatSidenavModule, MatListModule, MatDividerModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {
  title = 'vrp-frontend';
  estConnecte = false;
  utilisateur: any = null;

  constructor(private router: Router) {
    this.verifierConnexion();
  }

  verifierConnexion() {
    const token = localStorage.getItem('token');
    this.estConnecte = !!token;
    if (token) {
      this.utilisateur = {
        nomUtilisateur: localStorage.getItem('nomUtilisateur'),
        role: localStorage.getItem('role')
      };
    }
  }

  deconnexion() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('nomUtilisateur');
    this.estConnecte = false;
    this.utilisateur = null;
    this.router.navigate(['/connexion']);
  }

  naviguerVers(route: string) {
    this.router.navigate([route]);
  }

  estAdmin(): boolean {
    return this.utilisateur?.role === 'ADMIN';
  }

  @ViewChild('sidenav') sidenav!: MatSidenav;
}
