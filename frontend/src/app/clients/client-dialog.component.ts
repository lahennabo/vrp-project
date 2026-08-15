import { Component, Inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { ClientService, Client } from '../services/client.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';

@Component({
  selector: 'app-client-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSelectModule],
  templateUrl: './client-dialog.component.html',
  styleUrls: ['./client-dialog.component.scss']
})
export class ClientDialogComponent {
  clientForm: FormGroup;
  estEdition = false;

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<ClientDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: Client,
    private clientService: ClientService,
    private snackBar: MatSnackBar
  ) {
    this.estEdition = !!data.id;
    this.clientForm = this.fb.group({
      nom: [data.nom || '', Validators.required],
      adresse: [data.adresse || '', Validators.required],
      latitude: [data.latitude || ''],
      longitude: [data.longitude || ''],
      codePostal: [data.codePostal || ''],
      ville: [data.ville || '', Validators.required],
      pays: [data.pays || 'France'],
      quantiteDemandee: [data.quantiteDemandee || 0, Validators.required],
      fenetreDebut: [data.fenetreDebut || ''],
      fenetreFin: [data.fenetreFin || ''],
      tempsService: [data.tempsService || 30],
      priorite: [data.priorite || 1],
      telephone: [data.telephone || ''],
      email: [data.email || '']
    });
  }

  onSubmit() {
    if (this.clientForm.invalid) {
      return;
    }

    const clientData = this.clientForm.value;

    if (this.estEdition && this.data.id) {
      this.clientService.mettreAJourClient(this.data.id, clientData).subscribe({
        next: () => {
          this.snackBar.open('Client mis à jour avec succès', 'Fermer', { duration: 3000 });
          this.dialogRef.close(true);
        },
        error: () => {
          this.snackBar.open('Erreur lors de la mise à jour', 'Fermer', { duration: 3000 });
        }
      });
    } else {
      this.clientService.creerClient(clientData).subscribe({
        next: () => {
          this.snackBar.open('Client créé avec succès', 'Fermer', { duration: 3000 });
          this.dialogRef.close(true);
        },
        error: () => {
          this.snackBar.open('Erreur lors de la création', 'Fermer', { duration: 3000 });
        }
      });
    }
  }

  annuler() {
    this.dialogRef.close();
  }
}
