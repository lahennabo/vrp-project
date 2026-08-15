import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Client {
  id?: number;
  nom: string;
  adresse: string;
  latitude?: number;
  longitude?: number;
  codePostal?: string;
  ville?: string;
  pays?: string;
  quantiteDemandee?: number;
  fenetreDebut?: string;
  fenetreFin?: string;
  tempsService?: number;
  priorite?: number;
  telephone?: string;
  email?: string;
  estActif?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class ClientService {
  private apiUrl = 'http://localhost:8080/api/clients';

  constructor(private http: HttpClient) {}

  obtenirTousLesClients(): Observable<Client[]> {
    return this.http.get<Client[]>(this.apiUrl);
  }

  obtenirClientParId(id: number): Observable<Client> {
    return this.http.get<Client>(`${this.apiUrl}/${id}`);
  }

  obtenirClientsParVille(ville: string): Observable<Client[]> {
    return this.http.get<Client[]>(`${this.apiUrl}/ville/${ville}`);
  }

  creerClient(client: Client): Observable<Client> {
    return this.http.post<Client>(this.apiUrl, client);
  }

  mettreAJourClient(id: number, client: Client): Observable<Client> {
    return this.http.put<Client>(`${this.apiUrl}/${id}`, client);
  }

  supprimerClient(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
