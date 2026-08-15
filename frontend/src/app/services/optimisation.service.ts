import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class OptimisationService {
  private apiUrl = 'http://localhost:8080/api/optimisation';

  constructor(private http: HttpClient) {}

  lancerOptimisation(): Observable<{ message: string; taskId: string }> {
    return this.http.post<{ message: string; taskId: string }>(`${this.apiUrl}/lancer`, {});
  }

  obtenirStatut(taskId: string): Observable<{ message: string; taskId: string }> {
    return this.http.get<{ message: string; taskId: string }>(`${this.apiUrl}/statut/${taskId}`);
  }
}
