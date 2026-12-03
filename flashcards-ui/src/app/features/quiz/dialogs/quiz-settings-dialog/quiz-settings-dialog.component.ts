import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { StudyDirection } from '../../../study/models/study-direction/study-direction.type';
import { MAT_DIALOG_DATA, MatDialogContent, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatRadioModule } from '@angular/material/radio';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { FormsModule } from '@angular/forms';
import { MatAnchor, MatButtonModule } from '@angular/material/button';
import { MatOptionModule } from '@angular/material/core';
import { MatIconModule } from '@angular/material/icon';
import { LanguageService } from '../../../groups/services/language.service';
import { LanguageResponse } from '../../../groups/models/language-response';

export interface QuizSettings {
  studyDirection: StudyDirection,
  cardLimit: number | null;
}

export interface QuizSettingsDialogData {
  nativeLanguage: string;
  learningLanguage: string;
  nativeToLearningQuestionCount: number;
  nativeToLearningAnswerCount: number;
  learningToNativeQuestionCount: number;
  learningToNativeAnswerCount: number;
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
export class QuizSettingsDialogComponent implements OnInit {
  private dialogRef = inject(MatDialogRef<QuizSettingsDialogComponent, QuizSettings>);
  protected data = inject<QuizSettingsDialogData>(MAT_DIALOG_DATA);
  private languageService = inject(LanguageService);

  protected readonly minimumCards = 4;

  protected studyDirection: StudyDirection = 'NATIVE_TO_LEARNING';
  protected cardLimit: number | null = null;

  protected readonly cardLimitOptions = [4, 10, 15, 20];

  private languages = signal<LanguageResponse[]>([]);

  nativeLanguage = computed(() =>
    this.languages().find(
      language => language.code === this.data.nativeLanguage
    )?.nativeName ?? this.data.nativeLanguage
  );

  learningLanguage = computed(() =>
    this.languages().find(
      language => language.code === this.data.learningLanguage
    )?.nativeName ?? this.data.learningLanguage
  );

  get nativeToLearningDisabled(): boolean {
    return this.data.nativeToLearningQuestionCount < this.minimumCards ||
      this.data.nativeToLearningAnswerCount < this.minimumCards;
  }

  get learningToNativeDisabled(): boolean {
    return this.data.learningToNativeQuestionCount < this.minimumCards ||
      this.data.learningToNativeAnswerCount < this.minimumCards;
  }

  get selectedNativeToLearningEligibleCount(): number {
    return Math.min(this.data.nativeToLearningQuestionCount,
      this.data.nativeToLearningAnswerCount);
  }

  get selectedLearningToNativeEligibleCount(): number {
    return Math.min(this.data.learningToNativeQuestionCount
      ,this.data.learningToNativeAnswerCount);
  }

  get selectedEligibleCount(): number {
    return this.studyDirection === 'NATIVE_TO_LEARNING'
      ? this.selectedNativeToLearningEligibleCount
      : this.selectedLearningToNativeEligibleCount;
  }

  get canStartQuiz(): boolean {
    return this.selectedEligibleCount >= this.minimumCards;
  }

  constructor() {
    if (this.nativeToLearningDisabled && !this.learningToNativeDisabled) {
      this.studyDirection = 'LEARNING_TO_NATIVE';
    }
  }

  ngOnInit(): void {
    this.loadLanguages();
  }

  loadLanguages(): void {
    this.languageService.getLanguages().subscribe({
      next: response => this.languages.set(response),
      error: error => console.error('Failed to load languages: ', error)
    });
  }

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
