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
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, CommonModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent {
  registerForm: FormGroup;
  chargement = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {
    this.registerForm = this.fb.group({
      nomUtilisateur: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      // Le rôle n'est pas choisi ici : le serveur crée toujours un compte CLIENT.
      motDePasse: ['', [Validators.required, Validators.minLength(8)]]
    });
  }

  onSubmit() {
    if (this.registerForm.invalid) {
      return;
    }

    this.chargement = true;
    this.authService.inscription(this.registerForm.value).subscribe({
      next: (reponse) => {
        this.chargement = false;
        this.snackBar.open('Inscription réussie', 'Fermer', { duration: 3000 });
        this.router.navigate(['/connexion']);
      },
      error: (erreur) => {
        this.chargement = false;
        const message = erreur.status === 409
          ? (erreur.error?.message ?? 'Nom d\'utilisateur ou email déjà utilisé')
          : 'Erreur lors de l\'inscription';
        this.snackBar.open(message, 'Fermer', { duration: 4000 });
      }
    });
  }

  naviguerVersConnexion() {
    this.router.navigate(['/connexion']);
  }
}
