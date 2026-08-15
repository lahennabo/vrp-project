import { Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { AdminGuard } from './guards/admin.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/connexion', pathMatch: 'full' },
  { path: 'connexion', loadComponent: () => import('./auth/login/login.component').then(m => m.LoginComponent) },
  { path: 'inscription', loadComponent: () => import('./auth/register/register.component').then(m => m.RegisterComponent) },
  { path: 'tableau-de-bord', canActivate: [AuthGuard], loadComponent: () => import('./dashboard/dashboard.component').then(m => m.DashboardComponent) },
  { path: 'clients', canActivate: [AuthGuard], loadComponent: () => import('./clients/clients.component').then(m => m.ClientsComponent) },
  { path: 'vehicules', canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./vehicules/vehicules.component').then(m => m.VehiculesComponent) },
  { path: 'depots', canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./depots/depots.component').then(m => m.DepotsComponent) },
  { path: 'optimisation', canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./optimisation/optimisation.component').then(m => m.OptimisationComponent) },
  { path: 'tournees', canActivate: [AuthGuard], loadComponent: () => import('./tournees/tournees.component').then(m => m.TourneesComponent) },
  { path: 'carte', canActivate: [AuthGuard], loadComponent: () => import('./carte/carte.component').then(m => m.CarteComponent) },
  { path: '**', redirectTo: '/connexion' }
];
