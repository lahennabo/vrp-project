import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

interface Depot {
  id?: number;
  nom: string;
  adresse: string;
  latitude?: number;
  longitude?: number;
  codePostal?: string;
  ville?: string;
  pays?: string;
  estActif?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class DepotService {
  private apiUrl = 'http://localhost:8080/api/depots';

  constructor(private http: HttpClient) {}

  obtenirTousLesDepots(): Observable<Depot[]> {
    return this.http.get<Depot[]>(this.apiUrl);
  }

  obtenirDepotParId(id: number): Observable<Depot> {
    return this.http.get<Depot>(`${this.apiUrl}/${id}`);
  }

  creerDepot(depot: Depot): Observable<Depot> {
    return this.http.post<Depot>(this.apiUrl, depot);
  }

  mettreAJourDepot(id: number, depot: Depot): Observable<Depot> {
    return this.http.put<Depot>(`${this.apiUrl}/${id}`, depot);
  }

  supprimerDepot(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
