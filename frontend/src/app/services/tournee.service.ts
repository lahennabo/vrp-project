import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, forkJoin, map, of, switchMap } from 'rxjs';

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

  obtenirTourneesParPeriode(debut: string, fin: string): Observable<Tournee[]> {
    return this.http.get<Tournee[]>(`${this.apiUrl}/periode`, { params: { debut, fin } });
  }

  obtenirEtapes(tourneeId: number): Observable<EtapeTournee[]> {
    return this.http.get<EtapeTournee[]>(`${this.apiUrl}/${tourneeId}/etapes`);
  }

  /** Les étapes ne sont pas sérialisées avec la tournée : on les charge séparément. */
  obtenirTourneesAvecEtapes(): Observable<TourneeAvecEtapes[]> {
    return this.obtenirToutesLesTournees().pipe(
      switchMap(tournees => {
        if (tournees.length === 0) {
          return of([] as TourneeAvecEtapes[]);
        }
        return forkJoin(
          tournees.map(tournee =>
            this.obtenirEtapes(tournee.id!).pipe(map(etapes => ({ ...tournee, etapes })))
          )
        );
      })
    );
  }
}
