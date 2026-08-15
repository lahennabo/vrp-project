import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

interface Tournee {
  id?: number;
  vehicule?: { id: number; immatriculation: string; modele: string };
  dateTournee?: string;
  heureDepart?: string;
  heureArrivee?: string;
  distanceTotale?: number;
  tempsTotal?: number;
  coutTotal?: number;
  nombreClients?: number;
  statut?: string;
}

interface EtapeTournee {
  id?: number;
  ordreSequence?: number;
  distancePrecedent?: number;
  tempsPrecedent?: number;
  heureArrivee?: string;
  heureDepart?: string;
  typeEtape?: string;
  client?: { id: number; nom: string; latitude: number; longitude: number };
  depot?: { id: number; nom: string; latitude: number; longitude: number };
}

interface TourneeAvecEtapes extends Tournee {
  etapes?: EtapeTournee[];
}

@Injectable({
  providedIn: 'root'
})
export class TourneeService {
  private apiUrl = 'http://localhost:8080/api/tournees';

  constructor(private http: HttpClient) {}

  obtenirToutesLesTournees(): Observable<Tournee[]> {
    return this.http.get<Tournee[]>(this.apiUrl);
  }

  obtenirTourneeParId(id: number): Observable<Tournee> {
    return this.http.get<Tournee>(`${this.apiUrl}/${id}`);
  }

  obtenirTourneesParDate(date: string): Observable<Tournee[]> {
    return this.http.get<Tournee[]>(`${this.apiUrl}/date/${date}`);
  }

  obtenirTourneesAvecEtapes(): Observable<TourneeAvecEtapes[]> {
    return this.http.get<TourneeAvecEtapes[]>(this.apiUrl);
  }
}
