import { Injectable, NgZone } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import SockJS from 'sockjs-client';
import { Client } from 'stompjs';
import { Stomp } from 'stompjs/lib/stomp.js';

export interface ResultatOptimisation {
  statut: string;
  message: string;
  distanceTotale: number;
  nombreVehiculesUtilises: number;
  distanceMatrix: number[][];
  clientsNonServis: number[];
}

export interface MessageOptimisation {
  statut: 'EN_COURS' | 'SUCCES' | 'ERREUR';
  message: string;
  resultat?: ResultatOptimisation;
  tournees?: Array<{ id: number; tempsTotal?: number; coutTotal?: number }>;
}

@Injectable({
  providedIn: 'root'
})
export class OptimisationService {
  private apiUrl = 'http://localhost:8080/api/optimisation';
  private wsUrl = 'http://localhost:8080/ws-optimisation';
  private stompClient: Client | null = null;

  constructor(private http: HttpClient, private zone: NgZone) {}

  lancerOptimisation(taskId: string): Observable<{ message: string; taskId: string }> {
    return this.http.post<{ message: string; taskId: string }>(
      `${this.apiUrl}/lancer`, {}, { params: { taskId } });
  }

  /**
   * Suit l'avancement d'une tâche via le topic STOMP dédié.
   * `onAbonne` est appelé une fois l'abonnement effectif, pour ne perdre aucun message.
   */
  suivreOptimisation(taskId: string, onAbonne?: () => void): Observable<MessageOptimisation> {
    return new Observable<MessageOptimisation>(observateur => {
      this.fermerConnexion();

      const client = Stomp.over(new SockJS(this.wsUrl));
      client.debug = () => {};
      this.stompClient = client;

      // Les callbacks SockJS/STOMP s'exécutent hors de la zone Angular :
      // sans NgZone.run la vue ne serait jamais rafraîchie.
      client.connect({}, () => {
        client.subscribe(`/topic/optimisation/${taskId}`, message => {
          this.zone.run(() => observateur.next(JSON.parse(message.body) as MessageOptimisation));
        });
        this.zone.run(() => onAbonne?.());
      }, (erreur: any) => this.zone.run(() => observateur.error(erreur)));

      return () => this.fermerConnexion();
    });
  }

  fermerConnexion() {
    if (this.stompClient?.connected) {
      this.stompClient.disconnect(() => {});
    }
    this.stompClient = null;
  }
}
