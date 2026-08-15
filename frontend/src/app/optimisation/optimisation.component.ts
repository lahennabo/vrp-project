import { Component } from '@angular/core';
import { OptimisationService } from '../services/optimisation.service';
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
export class OptimisationComponent {
  calculEnCours = false;
  resultat: any = null;

  constructor(
    private optimisationService: OptimisationService,
    private snackBar: MatSnackBar
  ) {}

  lancerOptimisation() {
    this.calculEnCours = true;
    this.resultat = null;

    this.optimisationService.lancerOptimisation().subscribe({
      next: (reponse) => {
        this.snackBar.open('Calcul d\'optimisation lancé', 'Fermer', { duration: 3000 });
        this.simulerCalculAvecMatrice();
      },
      error: () => {
        this.calculEnCours = false;
        this.snackBar.open('Erreur lors du lancement du calcul', 'Fermer', { duration: 3000 });
      }
    });
  }

  simulerCalculAvecMatrice() {
    setTimeout(() => {
      this.calculEnCours = false;
      // Créer une matrice de distances exemple
      const matrixSize = 7; // 2 dépôts + 5 clients
      const distanceMatrix = [];
      
      for (let i = 0; i < matrixSize; i++) {
        const row = [];
        for (let j = 0; j < matrixSize; j++) {
          if (i === j) {
            row.push(0);
          } else {
            // Simuler des distances réalistes en mètres
            const distance = Math.abs(i - j) * 2000 + Math.random() * 1000;
            row.push(Math.round(distance));
          }
        }
        distanceMatrix.push(row);
      }

      console.log('Matrice générée:', distanceMatrix);

      this.resultat = {
        statut: 'SUCCES',
        distanceTotale: 12500,
        nombreVehiculesUtilises: 3,
        tempsTotal: 480,
        coutTotal: 6.25,
        distanceMatrix: distanceMatrix
      };
      console.log('Résultat complet:', this.resultat);
      this.snackBar.open('Optimisation terminée avec succès', 'Fermer', { duration: 3000 });
    }, 3000);
  }
}
