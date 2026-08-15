import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: '/connexion', pathMatch: 'full' },
  { path: 'connexion', loadComponent: () => import('./auth/login/login.component').then(m => m.LoginComponent) },
  { path: 'inscription', loadComponent: () => import('./auth/register/register.component').then(m => m.RegisterComponent) },
  { path: 'tableau-de-bord', loadComponent: () => import('./dashboard/dashboard.component').then(m => m.DashboardComponent) },
  { path: 'clients', loadComponent: () => import('./clients/clients.component').then(m => m.ClientsComponent) },
  { path: 'vehicules', loadComponent: () => import('./vehicules/vehicules.component').then(m => m.VehiculesComponent) },
  { path: 'depots', loadComponent: () => import('./depots/depots.component').then(m => m.DepotsComponent) },
  { path: 'optimisation', loadComponent: () => import('./optimisation/optimisation.component').then(m => m.OptimisationComponent) },
  { path: 'tournees', loadComponent: () => import('./tournees/tournees.component').then(m => m.TourneesComponent) },
  { path: 'carte', loadComponent: () => import('./carte/carte.component').then(m => m.CarteComponent) },
  { path: '**', redirectTo: '/connexion' }
];
