import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { VehiculeService } from '../services/vehicule.service';
import { DepotService } from '../services/depot.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';
import { VehiculeDialogComponent } from './vehicule-dialog.component';

@Component({
  selector: 'app-vehicules',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatIconModule, MatTableModule, MatProgressSpinnerModule, CommonModule],
  templateUrl: './vehicules.component.html',
  styleUrls: ['./vehicules.component.scss']
})
export class VehiculesComponent implements OnInit {
  vehicules: any[] = [];
  depots: any[] = [];
  colonnesAffichees = ['immatriculation', 'modele', 'capacitePoids', 'depot', 'actions'];
  chargement = true;
  estAdmin = false;

  constructor(
    private vehiculeService: VehiculeService,
    private depotService: DepotService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef,
    private dialog: MatDialog
  ) {
    this.estAdmin = localStorage.getItem('role') === 'ADMIN';
  }

  ngOnInit() {
    this.chargerVehicules();
    this.chargerDepots();
  }

  chargerVehicules() {
    this.chargement = true;
    this.vehiculeService.obtenirTousLesVehicules().subscribe({
      next: (data) => {
        this.vehicules = data;
        this.chargement = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.chargement = false;
        this.cdr.detectChanges();
        this.snackBar.open('Erreur lors du chargement des véhicules', 'Fermer', { duration: 3000 });
      }
    });
  }

  chargerDepots() {
    this.depotService.obtenirTousLesDepots().subscribe({
      next: (data) => {
        this.depots = data;
      }
    });
  }

  ouvrirDialogVehicule(vehicule?: any) {
    const dialogRef = this.dialog.open(VehiculeDialogComponent, {
      width: '600px',
      data: { vehicule: vehicule || {}, depots: this.depots }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        if (vehicule && vehicule.id) {
          this.vehiculeService.mettreAJourVehicule(vehicule.id, result).subscribe({
            next: () => {
              this.snackBar.open('Véhicule modifié avec succès', 'Fermer', { duration: 3000 });
              this.chargerVehicules();
            },
            error: () => {
              this.snackBar.open('Erreur lors de la modification', 'Fermer', { duration: 3000 });
            }
          });
        } else {
          this.vehiculeService.creerVehicule(result).subscribe({
            next: () => {
              this.snackBar.open('Véhicule créé avec succès', 'Fermer', { duration: 3000 });
              this.chargerVehicules();
            },
            error: () => {
              this.snackBar.open('Erreur lors de la création', 'Fermer', { duration: 3000 });
            }
          });
        }
      }
    });
  }

  supprimerVehicule(id: number) {
    if (confirm('Êtes-vous sûr de vouloir supprimer ce véhicule ?')) {
      this.vehiculeService.supprimerVehicule(id).subscribe({
        next: () => {
          this.snackBar.open('Véhicule supprimé avec succès', 'Fermer', { duration: 3000 });
          this.chargerVehicules();
        },
        error: () => {
          this.snackBar.open('Erreur lors de la suppression', 'Fermer', { duration: 3000 });
        }
      });
    }
  }
}
