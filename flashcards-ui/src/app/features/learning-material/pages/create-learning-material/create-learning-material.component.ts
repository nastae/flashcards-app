import { Component, inject, signal } from '@angular/core';
import { GroupsRoutingModule } from '../../../groups/groups-routing-module';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatAnchor } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { differentLanguageValidator } from '../../../../shared/validators/different-language.validator';
import { firstValueFrom } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { LanguageService } from '../../../groups/services/language.service';
import { toSignal } from '@angular/core/rxjs-interop';
import { LanguageResponse } from '../../../groups/models/language-response';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { youtubeUrlValidator } from '../../validators/youtube-url.validator';
import { CreateLearningMaterialRequest } from '../../models/create-learning-material-request';
import { LearningMaterialService } from '../../services/learning-material.service';

@Component({
  selector: 'app-create-learning-material',
  imports: [
    GroupsRoutingModule, 
    MatIconModule, 
    MatFormFieldModule, 
    MatSelectModule, 
    MatAnchor, 
    MatInputModule, 
    ReactiveFormsModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './create-learning-material.component.html',
  styleUrl: './create-learning-material.component.scss',
})
export class CreateLearningMaterialComponent {

  private readonly fb = inject(NonNullableFormBuilder);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);

  private readonly languageService = inject(LanguageService);
  private readonly learningMaterialService = inject(LearningMaterialService);

  readonly languages = toSignal(
    this.languageService.getLanguages(),
    {
      initialValue: [] as LanguageResponse[]
    }
  );

  readonly submitting = signal(false);

  readonly form = this.fb.group(
    {
      youtubeUrl: this.fb.control('', [
        Validators.required,
        youtubeUrlValidator
      ]),
      learningLanguageCode: this.fb.control('', Validators.required),
      nativeLanguageCode: this.fb.control('', Validators.required)
    },
    {
      validators: differentLanguageValidator
    }
  );

  async onSubmit(): Promise<void> {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);

    try {
      const request: CreateLearningMaterialRequest = this.form.getRawValue();

      const response = await firstValueFrom(
        this.learningMaterialService.createLearningMaterial(
          request
        )
      );

      this.snackBar.open(
        'Learning material generation started!',
        'Close',
        {
          duration: 3000
        }
      );

      await this.router.navigate([
        '/learning-material',
        response.id
      ]);
    } catch {
      this.snackBar.open(
        'Could not start learning material generation. Please try again.',
        'Close',
        {
          duration: 4000
        }
      );
    } finally {
      this.submitting.set(false);
    }
  }
}
