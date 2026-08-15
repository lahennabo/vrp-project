import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, CommonModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  loginForm: FormGroup;
  chargement = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {
    this.loginForm = this.fb.group({
      nomUtilisateur: ['', Validators.required],
      motDePasse: ['', Validators.required]
    });
  }

  onSubmit() {
    if (this.loginForm.invalid) {
      return;
    }

    this.chargement = true;
    const { nomUtilisateur, motDePasse } = this.loginForm.value;

    this.authService.connexion(nomUtilisateur, motDePasse).subscribe({
      next: (reponse) => {
        this.chargement = false;
        this.snackBar.open('Connexion réussie', 'Fermer', { duration: 3000 });
        this.router.navigate(['/tableau-de-bord']);
      },
      error: (erreur) => {
        this.chargement = false;
        this.snackBar.open('Erreur de connexion', 'Fermer', { duration: 3000 });
      }
    });
  }

  naviguerVersInscription() {
    this.router.navigate(['/inscription']);
  }
}
