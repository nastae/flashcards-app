import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { DeleteLearningMaterialDialogData } from '../../models/delete-learning-material-dialog-data.interface';

@Component({
  selector: 'app-delete-learning-material-dialog',
  imports: [MatButtonModule, MatIconModule],
  templateUrl: './delete-learning-material-dialog.component.html',
  styleUrl: './delete-learning-material-dialog.component.scss',
})
export class DeleteLearningMaterialDialogComponent {

  private readonly dialogRef = inject(
    MatDialogRef<DeleteLearningMaterialDialogComponent>
  );

  readonly data = inject<DeleteLearningMaterialDialogData>(
    MAT_DIALOG_DATA
  );

  close(): void {
    this.dialogRef.close(false);
  }

  confirmDelete(): void {
    this.dialogRef.close(true);
  }
}
