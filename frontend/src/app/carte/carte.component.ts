import { Component, AfterViewInit, OnInit, ChangeDetectorRef } from '@angular/core';
import * as L from 'leaflet';
import { ClientService } from '../services/client.service';
import { DepotService } from '../services/depot.service';
import { TourneeService } from '../services/tournee.service';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-carte',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, CommonModule],
  templateUrl: './carte.component.html',
  styleUrls: ['./carte.component.scss']
})
export class CarteComponent implements AfterViewInit, OnInit {
  private map: any;
  clients: any[] = [];
  depots: any[] = [];
  tournees: any[] = [];
  tourneeLayers: any[] = [];
  couleursTournees = ['#667eea', '#764ba2', '#f093fb', '#f5576c', '#4facfe', '#00f2fe'];
  afficherTournees = true;
  chargement = true;

  constructor(
    private clientService: ClientService,
    private depotService: DepotService,
    private tourneeService: TourneeService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.chargerDonnees();
  }

  ngAfterViewInit() {
    setTimeout(() => {
      this.initialiserCarte();
    }, 100);
  }

  initialiserCarte() {
    try {
      // Centrer sur la France pour voir Paris et Lyon
      this.map = L.map('map').setView([46.603354, 1.888334], 6);

      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors'
      }).addTo(this.map);

      // La carte est créée avant que le conteneur ait sa taille finale :
      // sans invalidateSize() les couches sont dessinées hors du cadre visible.
      this.map.invalidateSize();

      // Réafficher les couches maintenant que la carte est prête
      this.afficherClients();
      this.afficherDepots();
      this.afficherTournéesSurCarte();

      // Ajuster la vue pour inclure tous les marqueurs
      this.ajusterVue();
    } catch (error) {
      console.error('Erreur lors de l\'initialisation de la carte:', error);
    }
  }

  ajusterVue() {
    if (!this.map || this.clients.length === 0) return;
    
    const bounds = L.latLngBounds([]);
    
    // Ajouter les clients aux limites
    this.clients.forEach(client => {
      if (client.latitude && client.longitude) {
        bounds.extend([client.latitude, client.longitude]);
      }
    });
    
    // Ajouter les dépôts aux limites
    this.depots.forEach(depot => {
      if (depot.latitude && depot.longitude) {
        bounds.extend([depot.latitude, depot.longitude]);
      }
    });
    
    // Ajuster la vue de la carte pour inclure tous les marqueurs
    this.map.invalidateSize();
    this.map.fitBounds(bounds.pad(0.1));
  }

  chargerDonnees() {
    console.log('Chargement des données...');
    this.clientService.obtenirTousLesClients().subscribe(clients => {
      console.log('Clients reçus:', clients);
      this.clients = clients;
      this.afficherClients();
      this.chargement = false;
      this.cdr.detectChanges();
    }, error => {
      console.error('Erreur lors du chargement des clients:', error);
    });

    this.depotService.obtenirTousLesDepots().subscribe(depots => {
      console.log('Dépôts reçus:', depots);
      this.depots = depots;
      this.afficherDepots();
      this.cdr.detectChanges();
    }, error => {
      console.error('Erreur lors du chargement des dépôts:', error);
    });

    this.tourneeService.obtenirTourneesAvecEtapes().subscribe(tournees => {
      console.log('Tournées reçues:', tournees);
      this.tournees = tournees;
      this.afficherTournéesSurCarte();
      this.cdr.detectChanges();
    }, error => {
      console.error('Erreur lors du chargement des tournées:', error);
    });
  }

  afficherClients() {
    console.log('Affichage des clients, nombre:', this.clients.length);
    if (!this.map) {
      console.log('Carte non initialisée');
      return;
    }

    this.clients.forEach((client, index) => {
      console.log(`Client ${index}:`, client);
      if (client.latitude && client.longitude) {
        const marker = L.circleMarker([client.latitude, client.longitude], {
          radius: 8,
          fillColor: '#667eea',
          color: '#000',
          weight: 1,
          opacity: 1,
          fillOpacity: 0.8
        }).addTo(this.map);

        marker.bindPopup(`
          <b>${client.nom}</b><br>
          ${client.adresse}<br>
          ${client.ville}<br>
          Quantité: ${client.quantiteDemandee} kg
        `);
      } else {
        console.log('Client sans coordonnées:', client);
      }
    });
  }

  afficherDepots() {
    console.log('Affichage des dépôts, nombre:', this.depots.length);
    if (!this.map) {
      console.log('Carte non initialisée');
      return;
    }

    this.depots.forEach((depot, index) => {
      console.log(`Dépôt ${index}:`, depot);
      if (depot.latitude && depot.longitude) {
        const marker = L.marker([depot.latitude, depot.longitude], {
          icon: L.divIcon({
            className: 'custom-div-icon',
            html: '<div style="background-color: #764ba2; width: 20px; height: 20px; border-radius: 50%; border: 2px solid white;"></div>',
            iconSize: [20, 20],
            iconAnchor: [10, 10]
          })
        }).addTo(this.map);

        marker.bindPopup(`
          <b>${depot.nom}</b><br>
          ${depot.adresse}<br>
          ${depot.ville}
        `);
      } else {
        console.log('Dépôt sans coordonnées:', depot);
      }
    });
  }

  afficherTournéesSurCarte() {
    console.log('Affichage des tournées, nombre:', this.tournees.length);
    if (!this.map) {
      console.log('Carte non initialisée');
      return;
    }

    // Nettoyer les anciennes couches de tournées
    this.tourneeLayers.forEach(layer => {
      this.map.removeLayer(layer);
    });
    this.tourneeLayers = [];

    if (!this.afficherTournees) {
      return;
    }

    this.tournees.forEach((tournee, index) => {
      console.log(`Tournée ${index}:`, tournee);
      if (tournee.etapes && tournee.etapes.length > 0) {
        const couleur = this.couleursTournees[index % this.couleursTournees.length];
        this.afficherTournee(tournee, couleur);
      }
    });
  }

  afficherTournee(tournee: any, couleur: string) {
    const etapes = tournee.etapes;
    const latlngs: any[] = [];

    etapes.forEach((etape: any) => {
      let lat, lon;
      if (etape.client && etape.client.latitude && etape.client.longitude) {
        lat = etape.client.latitude;
        lon = etape.client.longitude;
      } else if (etape.depot && etape.depot.latitude && etape.depot.longitude) {
        lat = etape.depot.latitude;
        lon = etape.depot.longitude;
      } else {
        return;
      }

      latlngs.push([lat, lon]);

      // Ajouter un marqueur pour chaque étape
      const marker = L.circleMarker([lat, lon], {
        radius: 6,
        fillColor: couleur,
        color: '#000',
        weight: 1,
        opacity: 1,
        fillOpacity: 0.8
      }).addTo(this.map);

      marker.bindPopup(`
        <b>${etape.typeEtape}</b><br>
        ${etape.client ? etape.client.nom : etape.depot ? etape.depot.nom : 'Inconnu'}<br>
        Ordre: ${etape.ordreSequence}<br>
        Distance: ${etape.distancePrecedent ? (etape.distancePrecedent / 1000).toFixed(2) + ' km' : 'N/A'}<br>
        Temps: ${etape.tempsPrecedent ? etape.tempsPrecedent + ' min' : 'N/A'}
      `);

      this.tourneeLayers.push(marker);
    });

    // Dessiner la ligne de route
    if (latlngs.length > 1) {
      const polyline = L.polyline(latlngs, {
        color: couleur,
        weight: 3,
        opacity: 0.7
      }).addTo(this.map);

      polyline.bindPopup(`
        <b>Tournée ${tournee.id}</b><br>
        Véhicule: ${tournee.vehicule?.immatriculation || 'N/A'}<br>
        Distance totale: ${(tournee.distanceTotale / 1000).toFixed(2)} km<br>
        Clients: ${tournee.nombreClients}<br>
        Statut: ${tournee.statut}
      `);

      this.tourneeLayers.push(polyline);
    }
  }

  toggleTournees() {
    this.afficherTournees = !this.afficherTournees;
    this.afficherTournéesSurCarte();
  }
}
