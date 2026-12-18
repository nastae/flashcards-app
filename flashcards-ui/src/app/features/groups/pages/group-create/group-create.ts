import { LanguageService } from './../../services/language.service';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, NgForm, ReactiveFormsModule, Validators } from '@angular/forms';
import { Group } from '../../services/group';
import { GroupRequest } from '../../models/group-request';
import { MatCardModule } from '@angular/material/card';
import { MatError, MatFormField, MatFormFieldModule, MatLabel } from '@angular/material/form-field';
import { MatInput, MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { MatSelectModule } from '@angular/material/select';
import { LanguageResponse } from '../../models/language-response';
import { differentLanguageValidator } from '../../../../shared/validators/different-language.validator';
import { MatIconModule } from '@angular/material/icon';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';

@Component({
  selector: 'app-group-create',
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatCardModule,
    MatInputModule,
    MatButtonModule,
    MatSnackBarModule,
    // MatFormField,
    // MatLabel,
    // MatInput,
    // MatError
    MatSelectModule,
    MatIconModule,
    MatSlideToggleModule
],
  templateUrl: './group-create.html',
  styleUrl: './group-create.scss',
})
export class GroupCreate implements OnInit {

  readonly languages = signal<LanguageResponse[]>([]);

  // TODO: add creation logic and html

  private fb = inject(FormBuilder);
  private groupService = inject(Group);
  private snackBar = inject(MatSnackBar);
  private router = inject(Router);
  private readonly languageService = inject(LanguageService);

  form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    nativeLanguageCode: ['', Validators.required],
    learningLanguageCode: ['', Validators.required],
    isPublic: [false]
  },
  {
    validators: differentLanguageValidator
  });

  successMessage = '';
  errorMessage = '';

  constructor() {}

  ngOnInit(): void {
    this.languageService.getLanguages().subscribe({
      next: languages => this.languages.set(languages),
      error: error => {
        console.error('Failed to load languages: ', error);
        this.snackBar.open('Failed to load languages', 'Close', {
          duration: 3000
        });
      }
    });
  }

  submit(formDirective: any) {
    if (this.form.invalid) {
      return;
    }

    const request: GroupRequest = this.form.getRawValue();
    this.groupService.createGroup(request).subscribe({
      next: (res) => {
        // this.successMessage = 'Group created successfully!';
        // this.errorMessage = '';
        this.snackBar.open('Group created ✅', 'Close', {
          duration: 2000,
          verticalPosition: 'bottom',
          panelClass: ['mobile-snackbar']
        });
        this.form.reset();
        // this.form.markAsPristine();
        // this.form.markAsUntouched();
        formDirective.resetForm();
        setTimeout(() => {
          this.router.navigate(['groups']);
        }, 500);
      },
      error: () => {
        // this.errorMessage = 'Failed to create group';
        // this.successMessage = '';
        this.snackBar.open('Error creating group ❌', 'Close', {
          duration: 2000,
          verticalPosition: 'bottom',
          panelClass: ['mobile-snackbar']
        });
      }
    })
  }
}
