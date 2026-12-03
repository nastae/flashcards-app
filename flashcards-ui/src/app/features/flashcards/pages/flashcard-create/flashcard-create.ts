import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from "@angular/material/card";
import { MatFormFieldModule } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { MatAnchor } from "@angular/material/button";
import { ActivatedRoute, Router } from '@angular/router';
import { FlashcardRequest } from '../../models/flashcard-request';
import { Flashcard } from '../../services/flashcard';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { CloudinaryService } from '../../../../shared/cloudinary.service';
import { Group } from '../../../groups/services/group';
import { LanguageService } from '../../../groups/services/language.service';
import { catchError, EMPTY, forkJoin } from 'rxjs';

@Component({
  selector: 'app-flashcard-create',
  imports: [MatCardModule, ReactiveFormsModule, MatFormFieldModule, MatInput, MatAnchor, MatButtonToggleModule],
  templateUrl: './flashcard-create.html',
  styleUrl: './flashcard-create.scss',
})
export class FlashcardCreate implements OnInit {
  private fb = inject(FormBuilder);
  private flashcardService = inject(Flashcard);
  private snackBar = inject(MatSnackBar);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private cloudinaryService = inject(CloudinaryService);
  private readonly groupService = inject(Group);
  private readonly languageService = inject(LanguageService);

  private groupId!: string;

  nativeLanguageName = signal('Native language');
  learningLanguageName = signal('Learning language');

  form = this.fb.nonNullable.group({
    frontText: ['', Validators.required],
    backText: ['', Validators.required],
    imageUrl: [''],
    nativeWord: ['', Validators.maxLength(255)]
  });

  imageSource: 'url' | 'upload' | 'ai' = 'url';

  selectedFile: File | null = null;
  isSubmitting = false;

  ngOnInit(): void {
    this.groupId = this.route.snapshot.paramMap.get("id")!;

    this.loadGroupLanguages();
  }

  private loadGroupLanguages(): void {
    forkJoin({
      group: this.groupService.getById(Number(this.groupId)).pipe(
        catchError(error => {
          console.error('Failed to load group: ', error);
          this.snackBar.open('Failed to load group.', 'Close', {
            duration: 3000
          })
          return EMPTY;
        })
      ),
      languages: this.languageService.getLanguages().pipe(
        catchError(error => {
          console.error('Failed to load languages: ', error);
          this.snackBar.open('Failed to load languages.', 'Close', {
            duration: 3000
          })
          return EMPTY;
        })
      )
    }).subscribe({
      next: ({group, languages}) => {
        const nativeLanguage = languages.find(
          language => language.code === group.nativeLanguageCode
        );

        const learningLanguage = languages.find(
          language => language.code === group.learningLanguageCode
        );

        this.nativeLanguageName.set(
          nativeLanguage?.nativeName ?? 'Native language'
        );
        this.learningLanguageName.set(
          learningLanguage?.englishName ?? 'Learning language'
        );
      }
    });
  }

  // TODO: make proper error handling
  submit(formDirective: any) {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    if (this.imageSource === 'upload' && !this.selectedFile) {
      this.snackBar.open('Please select an image', 'Close', {
        duration: 2000,
        verticalPosition: 'bottom',
        panelClass: ['mobile-snackbar']
      });

      return;
    }

    if (this.isSubmitting) {
      return;
    }

    if (this.imageSource === 'upload') {
      this.uploadAndCreateFlashcard(formDirective);
      return;
    }

    const imageUrl = this.imageSource === 'url' 
      ? this.form.controls.imageUrl.value
      : '';

    // this.createFlashcard(formDirective, this.form.getRawValue().imageUrl);
    this.createFlashcard(formDirective, imageUrl);

    // const request: FlashcardRequest = this.form.getRawValue();

    // this.flashcardService.createFlashcard(this.groupId, request).subscribe({
    //   next: () => {
    //     this.snackBar.open('Flashcard created ✅', 'Close', {
    //       duration: 2000,
    //       verticalPosition: 'bottom',
    //       panelClass: ['mobile-snackbar']
    //     });

    //     // TODO: check if needed this.form.reset() (and check on group creation page ts file also)
    //     this.form.reset();
    //     formDirective.resetForm();

    //     setTimeout(() => {
    //       this.router.navigate(['/groups', this.groupId]);
    //     }, 500);
    //   },
    //   error: (err) => {
    //     console.log(err);

    //     this.snackBar.open('Error creating flashcard ❌', 'Close', {
    //       duration: 2000,
    //       verticalPosition: 'bottom',
    //       panelClass: ['mobile-snackbar']
    //     });
    //   }
    // });
  }

  private uploadAndCreateFlashcard(formDirective: any): void {
    if (!this.selectedFile) {
      return;
    }

    this.isSubmitting = true;

    this.cloudinaryService.uploadImage(this.selectedFile).subscribe({
      next: (imageUrl) => {
        this.createFlashcard(formDirective, imageUrl);
        this.isSubmitting = false;
      },
      // TODO: make proper error handling
      error: (err) => {
        console.log(err);

        this.snackBar.open('Error uploading image ❌', 'Close', {
          duration: 2000,
          verticalPosition: 'bottom',
          panelClass: ['mobile-snackbar']
        });

        this.isSubmitting = false;
      }
    });
  }

  private createFlashcard(formDirective: any, imageUrl: string): void {

    this.isSubmitting = true;

    const request: FlashcardRequest = {
      ...this.form.getRawValue(),
      nativeWord: this.form.controls.nativeWord.value.trim() || null,
      imageUrl,

      generateImageWithAi: this.imageSource === 'ai'
    }

    this.flashcardService
      .createFlashcard(this.groupId, request)
      .subscribe({
        next: () => {
          this.isSubmitting = false;

          this.snackBar.open(
            this.imageSource === 'ai'
              ? 'Flashcard created. Image generation will run in the background.' 
              : 'Flashcard created ✅', 
            'Close', {
              duration: 2000,
              verticalPosition: 'bottom',
              panelClass: ['mobile-snackbar']
            }
          );

          this.form.reset();
          formDirective.resetForm();

          this.selectedFile = null;
          this.imageSource = 'url';

          setTimeout(() => {
            this.router.navigate(['/groups', this.groupId]);
          }, 500);
        },
        // TODO: add proper error handling
        error: (err) => {
          this.isSubmitting = false;
          console.log(err);

          this.snackBar.open('Error creating flashcard ❌', 'Close', {
            duration: 2000,
            verticalPosition: 'bottom',
            panelClass: ['mobile-snackbar']
          });
        }
      });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;

    if (!input.files || input.files.length === 0) {
      this.selectedFile = null;
      return;
    }

    this.selectedFile = input.files[0];
  }

  onImageSourceChange(source: 'url' | 'upload' | 'ai'): void {
    this.imageSource = source;

    const imageUrlControl = this.form.controls.imageUrl;
    // TODO: maybe not used and remove
    const aiPrompt = {
      word: this.form.controls.frontText,
      description: this.form.controls.backText
    }

    this.selectedFile = null;

    if (source === 'url') {
      imageUrlControl.setValidators([
        // Validators.required
        Validators.pattern(/^https?:\/\/.+/)
      ]);
    } else {
      imageUrlControl.clearValidators();
      imageUrlControl.setValue('');
    }

    imageUrlControl.updateValueAndValidity();
  }
}
