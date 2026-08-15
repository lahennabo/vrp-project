import { Component, OnDestroy, ViewChild } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatDividerModule } from '@angular/material/divider';
import { MatSidenav } from '@angular/material/sidenav';
import { Subscription } from 'rxjs';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, MatToolbarModule, MatButtonModule, MatIconModule, MatMenuModule, MatSidenavModule, MatListModule, MatDividerModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnDestroy {
  title = 'vrp-frontend';
  estConnecte = false;
  utilisateur: any = null;

  private abonnement: Subscription;

  constructor(private router: Router, private authService: AuthService) {
    // La barre d'outils suit l'état de connexion sans rechargement de page.
    this.abonnement = this.authService.utilisateurConnecte$.subscribe(utilisateur => {
      this.utilisateur = utilisateur;
      this.estConnecte = !!utilisateur;
    });
  }

  ngOnDestroy() {
    this.abonnement.unsubscribe();
  }

  deconnexion() {
    this.authService.deconnexion();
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
