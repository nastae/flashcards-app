import { Component, inject } from '@angular/core';
import { StudyDirection } from '../../../study/models/study-direction/study-direction.type';
import { MAT_DIALOG_DATA, MatDialogContent, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatRadioModule } from '@angular/material/radio';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { FormsModule } from '@angular/forms';
import { MatAnchor, MatButtonModule } from '@angular/material/button';
import { MatOptionModule } from '@angular/material/core';
import { MatIconModule } from '@angular/material/icon';

export interface QuizSettings {
  studyDirection: StudyDirection,
  cardLimit: number | null;
}

export interface QuizSettingsDialogData {
  nativeLanguage: string;
  learningLanguage: string;
  availableCards: number;
}

@Component({
  selector: 'app-quiz-settings-dialog',
  imports: [
    MatDialogContent,
    MatRadioModule,
    MatFormFieldModule,
    MatSelectModule,
    FormsModule,
    MatDialogModule,
    MatOptionModule,
    MatButtonModule,
    MatIconModule
],
  templateUrl: './quiz-settings-dialog.component.html',
  styleUrl: './quiz-settings-dialog.component.scss',
})
export class QuizSettingsDialogComponent {
  private dialogRef = inject(MatDialogRef<QuizSettingsDialogComponent, QuizSettings>);
  protected data = inject<QuizSettingsDialogData>(MAT_DIALOG_DATA);

  protected studyDirection: StudyDirection = 'NATIVE_TO_LEARNING';
  protected cardLimit: number | null = null;

  protected readonly cardLimitOptions = [4, 10, 15, 20];

  cancel(): void {
    this.dialogRef.close();
  }

  save(): void {
    const questionLimit = this.cardLimit === 0
      ? null
      : this.cardLimit;

    this.dialogRef.close({
      studyDirection: this.studyDirection,
      cardLimit: questionLimit
    } as QuizSettings);
  }
}
