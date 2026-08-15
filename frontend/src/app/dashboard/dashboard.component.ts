import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ClientService } from '../services/client.service';
import { VehiculeService } from '../services/vehicule.service';
import { TourneeService } from '../services/tournee.service';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [MatCardModule, MatIconModule, MatProgressSpinnerModule, CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  statistiques = {
    totalClients: 0,
    totalVehicules: 0,
    totalTournees: 0,
    vehiculesActifs: 0
  };
  chargement = false;

  constructor(
    private clientService: ClientService,
    private vehiculeService: VehiculeService,
    private tourneeService: TourneeService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.chargerStatistiques();
  }

  chargerStatistiques() {
    console.log('Dashboard - Chargement des statistiques');
    
    this.clientService.obtenirTousLesClients().subscribe({
      next: (clients) => {
        console.log('Dashboard - Clients reçus:', clients);
        this.statistiques.totalClients = clients.length;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Dashboard - Erreur lors du chargement des clients:', error);
      }
    });

    this.vehiculeService.obtenirTousLesVehicules().subscribe({
      next: (vehicules) => {
        console.log('Dashboard - Véhicules reçus:', vehicules);
        this.statistiques.totalVehicules = vehicules.length;
        this.statistiques.vehiculesActifs = vehicules.filter(v => v.estActif).length;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Dashboard - Erreur lors du chargement des véhicules:', error);
      }
    });

    this.tourneeService.obtenirToutesLesTournees().subscribe({
      next: (tournees) => {
        console.log('Dashboard - Tournées reçues:', tournees);
        this.statistiques.totalTournees = tournees.length;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Dashboard - Erreur lors du chargement des tournées:', error);
      }
    });
  }
}
