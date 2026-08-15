import { Component, Inject } from '@angular/core';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-depot-dialog',
  standalone: true,
  imports: [MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule, FormsModule],
  templateUrl: './depot-dialog.component.html',
  styleUrls: ['./depot-dialog.component.scss']
})
export class DepotDialogComponent {
  depot: any = {};

  constructor(
    public dialogRef: MatDialogRef<DepotDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {
    if (data) {
      this.depot = { ...data };
    }
  }

  onSave() {
    this.dialogRef.close(this.depot);
  }

  onCancel() {
    this.dialogRef.close();
  }
}
