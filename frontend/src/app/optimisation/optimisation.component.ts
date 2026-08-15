import { ChangeDetectorRef, Component, OnDestroy } from '@angular/core';
import { OptimisationService, MessageOptimisation } from '../services/optimisation.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-optimisation',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, CommonModule],
  templateUrl: './optimisation.component.html',
  styleUrls: ['./optimisation.component.scss']
})
export class OptimisationComponent implements OnDestroy {
  calculEnCours = false;
  resultat: any = null;

  constructor(
    private optimisationService: OptimisationService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnDestroy() {
    this.optimisationService.fermerConnexion();
  }

  lancerOptimisation() {
    this.calculEnCours = true;
    this.resultat = null;

    // Le calcul n'est lancé qu'une fois l'abonnement au topic effectif.
    const taskId = crypto.randomUUID();
    this.optimisationService.suivreOptimisation(taskId, () => this.demarrerCalcul(taskId)).subscribe({
      next: (message) => this.traiterMessage(message),
      error: () => {
        this.calculEnCours = false;
        this.snackBar.open('Connexion au suivi d\'optimisation impossible', 'Fermer', { duration: 4000 });
        this.cdr.markForCheck();
      }
    });
  }

  private demarrerCalcul(taskId: string) {
    this.optimisationService.lancerOptimisation(taskId).subscribe({
      next: () => this.snackBar.open('Calcul d\'optimisation lancé', 'Fermer', { duration: 3000 }),
      error: () => {
        this.calculEnCours = false;
        this.optimisationService.fermerConnexion();
        this.snackBar.open('Erreur lors du lancement du calcul', 'Fermer', { duration: 3000 });
        this.cdr.markForCheck();
      }
    });
  }

  /**
   * Les messages STOMP arrivent hors du cycle de detection : l'application est
   * sans zone, il faut donc demander explicitement un rafraichissement.
   */
  private traiterMessage(message: MessageOptimisation) {
    if (message.statut === 'EN_COURS') {
      return;
    }

    this.calculEnCours = false;
    this.optimisationService.fermerConnexion();

    if (message.statut !== 'SUCCES' || !message.resultat) {
      this.snackBar.open(message.message || 'Erreur lors de l\'optimisation', 'Fermer', { duration: 5000 });
      this.cdr.markForCheck();
      return;
    }

    const tournees = message.tournees ?? [];
    this.resultat = {
      statut: message.resultat.statut,
      distanceTotale: +(message.resultat.distanceTotale / 1000).toFixed(2),
      nombreVehiculesUtilises: message.resultat.nombreVehiculesUtilises,
      tempsTotal: tournees.reduce((total, t) => total + (t.tempsTotal ?? 0), 0),
      coutTotal: +tournees.reduce((total, t) => total + (t.coutTotal ?? 0), 0).toFixed(2),
      distanceMatrix: message.resultat.distanceMatrix
    };

    this.snackBar.open(message.message || 'Optimisation terminée', 'Fermer', { duration: 4000 });
    this.cdr.markForCheck();
  }
}
