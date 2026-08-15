import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';

interface Utilisateur {
  nomUtilisateur: string;
  role: string;
  email?: string;
}

interface ReponseConnexion {
  token: string;
  role: string;
  nomUtilisateur: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth';
  private utilisateurConnecteSubject = new BehaviorSubject<Utilisateur | null>(null);
  utilisateurConnecte$ = this.utilisateurConnecteSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) {
    this.chargerUtilisateur();
  }

  inscription(utilisateur: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/inscription`, utilisateur);
  }

  connexion(nomUtilisateur: string, motDePasse: string): Observable<ReponseConnexion> {
    return this.http.post<ReponseConnexion>(`${this.apiUrl}/connexion`, {
      nomUtilisateur,
      motDePasse
    }).pipe(
      tap(reponse => {
        localStorage.setItem('token', reponse.token);
        localStorage.setItem('role', reponse.role);
        localStorage.setItem('nomUtilisateur', reponse.nomUtilisateur);
        this.utilisateurConnecteSubject.next({
          nomUtilisateur: reponse.nomUtilisateur,
          role: reponse.role
        });
      })
    );
  }

  deconnexion() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('nomUtilisateur');
    this.utilisateurConnecteSubject.next(null);
  }

  estConnecte(): boolean {
    return !!localStorage.getItem('token');
  }

  getRole(): string | null {
    return localStorage.getItem('role');
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  estAdmin(): boolean {
    return this.getRole() === 'ADMIN';
  }

  private chargerUtilisateur() {
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');
    const nomUtilisateur = localStorage.getItem('nomUtilisateur');
    
    if (token && role && nomUtilisateur) {
      this.utilisateurConnecteSubject.next({
        nomUtilisateur,
        role
      });
    }
  }
}
