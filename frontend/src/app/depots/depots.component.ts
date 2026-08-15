import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { DepotService } from '../services/depot.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';
import { DepotDialogComponent } from './depot-dialog.component';

@Component({
  selector: 'app-depots',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatIconModule, MatTableModule, MatProgressSpinnerModule, CommonModule],
  templateUrl: './depots.component.html',
  styleUrls: ['./depots.component.scss']
})
export class DepotsComponent implements OnInit {
  depots: any[] = [];
  colonnesAffichees = ['nom', 'adresse', 'ville', 'actions'];
  chargement = true;

  constructor(
    private depotService: DepotService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef,
    private dialog: MatDialog
  ) {}

  ngOnInit() {
    this.chargerDepots();
  }

  chargerDepots() {
    this.chargement = true;
    this.depotService.obtenirTousLesDepots().subscribe({
      next: (data) => {
        this.depots = data;
        this.chargement = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.chargement = false;
        this.cdr.detectChanges();
        this.snackBar.open('Erreur lors du chargement des dépôts', 'Fermer', { duration: 3000 });
      }
    });
  }

  ouvrirDialogDepot(depot?: any) {
    const dialogRef = this.dialog.open(DepotDialogComponent, {
      width: '600px',
      data: depot || {}
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        if (depot && depot.id) {
          this.depotService.mettreAJourDepot(depot.id, result).subscribe({
            next: () => {
              this.snackBar.open('Dépôt modifié avec succès', 'Fermer', { duration: 3000 });
              this.chargerDepots();
            },
            error: () => {
              this.snackBar.open('Erreur lors de la modification', 'Fermer', { duration: 3000 });
            }
          });
        } else {
          this.depotService.creerDepot(result).subscribe({
            next: () => {
              this.snackBar.open('Dépôt créé avec succès', 'Fermer', { duration: 3000 });
              this.chargerDepots();
            },
            error: () => {
              this.snackBar.open('Erreur lors de la création', 'Fermer', { duration: 3000 });
            }
          });
        }
      }
    });
  }

  supprimerDepot(id: number) {
    if (confirm('Êtes-vous sûr de vouloir supprimer ce dépôt ?')) {
      this.depotService.supprimerDepot(id).subscribe({
        next: () => {
          this.snackBar.open('Dépôt supprimé avec succès', 'Fermer', { duration: 3000 });
          this.chargerDepots();
        },
        error: () => {
          this.snackBar.open('Erreur lors de la suppression', 'Fermer', { duration: 3000 });
        }
      });
    }
  }
}
