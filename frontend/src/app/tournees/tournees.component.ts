import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { TourneeService } from '../services/tournee.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-tournees',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatIconModule, MatTableModule, MatProgressSpinnerModule, CommonModule],
  templateUrl: './tournees.component.html',
  styleUrls: ['./tournees.component.scss']
})
export class TourneesComponent implements OnInit {
  tournees: any[] = [];
  colonnesAffichees = ['vehicule', 'dateTournee', 'distanceTotale', 'nombreClients', 'statut', 'actions'];
  chargement = true;

  constructor(
    private tourneeService: TourneeService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.chargerTournees();
  }

  chargerTournees() {
    this.chargement = true;
    this.tourneeService.obtenirToutesLesTournees().subscribe({
      next: (data) => {
        this.tournees = data;
        this.chargement = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.chargement = false;
        this.cdr.detectChanges();
        this.snackBar.open('Erreur lors du chargement des tournées', 'Fermer', { duration: 3000 });
      }
    });
  }
}
