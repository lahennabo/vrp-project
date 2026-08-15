import { Component, Inject } from '@angular/core';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-vehicule-dialog',
  standalone: true,
  imports: [MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSelectModule, FormsModule],
  templateUrl: './vehicule-dialog.component.html',
  styleUrls: ['./vehicule-dialog.component.scss']
})
export class VehiculeDialogComponent {
  vehicule: any = {};
  depots: any[] = [];

  constructor(
    public dialogRef: MatDialogRef<VehiculeDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {
    if (data) {
      this.vehicule = { ...data.vehicule };
      this.depots = data.depots || [];
    }
  }

  onSave() {
    this.dialogRef.close(this.vehicule);
  }

  onCancel() {
    this.dialogRef.close();
  }
}
