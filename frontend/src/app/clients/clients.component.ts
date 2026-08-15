import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ClientService, Client } from '../services/client.service';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ClientDialogComponent } from './client-dialog.component';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-clients',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatIconModule, MatTableModule, MatProgressSpinnerModule, CommonModule],
  templateUrl: './clients.component.html',
  styleUrls: ['./clients.component.scss']
})
export class ClientsComponent implements OnInit {
  clients: Client[] = [];
  colonnesAffichees = ['nom', 'adresse', 'ville', 'quantiteDemandee', 'actions'];
  chargement = true;
  estAdmin = false;

  constructor(
    private clientService: ClientService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {
    this.estAdmin = localStorage.getItem('role') === 'ADMIN';
  }

  ngOnInit() {
    this.chargerClients();
  }

  chargerClients() {
    this.chargement = true;
    this.clientService.obtenirTousLesClients().subscribe({
      next: (data) => {
        this.clients = data;
        this.chargement = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.chargement = false;
        this.cdr.detectChanges();
        this.snackBar.open('Erreur lors du chargement des clients', 'Fermer', { duration: 3000 });
      }
    });
  }

  ouvrirDialogClient(client?: Client) {
    const dialogRef = this.dialog.open(ClientDialogComponent, {
      width: '600px',
      data: client || {}
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.chargerClients();
      }
    });
  }

  supprimerClient(id: number) {
    if (confirm('Êtes-vous sûr de vouloir supprimer ce client ?')) {
      this.clientService.supprimerClient(id).subscribe({
        next: () => {
          this.snackBar.open('Client supprimé avec succès', 'Fermer', { duration: 3000 });
          this.chargerClients();
        },
        error: () => {
          this.snackBar.open('Erreur lors de la suppression', 'Fermer', { duration: 3000 });
        }
      });
    }
  }
}
