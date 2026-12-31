import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatAnchor, MatIconButton } from '@angular/material/button';
import { GroupsRoutingModule } from '../../../groups/groups-routing-module';
import { catchError, debounceTime, distinctUntilChanged, EMPTY, finalize, Observable, Subject, switchMap, tap } from 'rxjs';
import { GroupResponse } from '../../../groups/models/group-response';
import { Group } from '../../../groups/services/group';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatMenuModule } from '@angular/material/menu';
import { LanguageService } from '../../../groups/services/language.service';
import { QuizSettings, QuizSettingsDialogComponent, QuizSettingsDialogData } from '../../../quiz/dialogs/quiz-settings-dialog/quiz-settings-dialog.component';
import { MatDialog } from '@angular/material/dialog';
import { QuizService } from '../../../quiz/services/quiz.service';
import { StartQuizRequest } from '../../../quiz/models/start-quiz-request.interface';
import { Router } from '@angular/router';
import { RelativeTimePipe } from '../../../../shared/pipes/relative-time-pipe';
import { GroupSortOption } from '../../models/group-sort-option.type';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { LearningMaterialService } from '../../../learning-material/services/learning-material.service';
import { LearningMaterialResponse } from '../../../learning-material/models/learning-material-response';
import { EnumLabelPipe } from '../../../../shared/pipes/enum-label-pipe';
import { DatePipe } from '@angular/common';
import { MatSnackBar } from '@angular/material/snack-bar';
import { DeleteLearningMaterialDialogComponent } from '../../../learning-material/dialogs/delete-learning-material-dialog/delete-learning-material-dialog.component';

type LearningTab = 'groups' | 'learning-materials';

@Component({
  selector: 'app-my-learning',
  imports: [
    MatIconModule,
    MatAnchor,
    GroupsRoutingModule,
    MatMenuModule,
    MatIconButton,
    RelativeTimePipe,
    MatFormFieldModule,
    MatSelectModule,
    EnumLabelPipe,
    DatePipe
],
  templateUrl: './my-learning.html',
  styleUrl: './my-learning.scss',
})
export class MyLearning implements OnInit {
  private readonly destroyRef = inject(DestroyRef);

  private readonly groupService = inject(Group);
  private readonly learningMaterialService = inject(LearningMaterialService);

  private readonly loadRequests$ = new Subject<void>();
  private readonly searchRequests$ = new Subject<string>();

  private readonly languageService = inject(LanguageService);

  private quizService = inject(QuizService);
  private router = inject(Router);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar); 

  private readonly TAB_LABELS: Record<LearningTab, string> = {
    groups: 'groups',
    'learning-materials': 'learning materials'
  }

  readonly pageSize: number = 9;

  readonly activeTab = signal<LearningTab>('groups');

  readonly searchQuery = signal('');

  readonly groups = signal<GroupResponse[]>([]);
  readonly learningMaterials = signal<LearningMaterialResponse[]>([]);

  readonly languagesNames = signal<Record<string, string>>({});

  readonly groupPage = signal(0);
  readonly learningMaterialPage = signal(0);

  readonly groupTotalPages = signal(0);
  readonly learningMaterialTotalPages = signal(0);

  readonly groupTotalElements = signal(0);
  readonly learningMaterialTotalElements = signal(0);

  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);

  readonly sortBy = signal<GroupSortOption>('LAST_STUDIED');

  readonly currentPage = computed(() =>
    this.activeTab() === 'groups'
      ? this.groupPage()
      : this.learningMaterialPage()
  );

  readonly totalPages = computed(() =>
    this.activeTab() === 'groups'
      ? this.groupTotalPages()
      : this.learningMaterialTotalPages()
  );

  readonly totalElements = computed(() => 
    this.activeTab() === 'groups'
      ? this.groupTotalElements()
      : this.learningMaterialTotalElements()
  );

  readonly pages = computed(() => {
    const total = this.totalPages();
    const current = this.currentPage();

    const start = Math.max(0, current - 2);
    const end = Math.min(total - 1, start + 2);
    const adjustedStart = Math.max(0, end - 2);

    return Array.from(
      { length: end - adjustedStart + 1 },
      (_, i) => adjustedStart + i
    );
  });

  ngOnInit(): void {
    this.loadLanguages();

    this.loadRequests$
      .pipe(
        switchMap(() => {
          const tab = this.activeTab();

          this.loading.set(true);
          this.errorMessage.set(null);
          
          let request$: Observable<unknown>;
          switch (tab) {
            case 'groups':
              request$ = this.getGroups().pipe(
                tap(page => {
                  this.groups.set(page.content);
                  this.groupPage.set(page.number);
                  this.groupTotalPages.set(page.totalPages);
                  this.groupTotalElements.set(page.totalElements);
                })
              );
              break;
            case 'learning-materials':
              request$ = this.getLearningMaterials().pipe(
                tap(page => {
                  this.learningMaterials.set(page.content);
                  this.learningMaterialTotalPages.set(page.totalPages);
                  this.learningMaterialTotalElements.set(page.totalElements);
                  this.learningMaterialPage.set(page.number);
                })
              );
              break;
            default: {
              const exhaustiveCheck: never = tab;
              return EMPTY;
            }
          }

          return request$.pipe(
            catchError(() => {
              this.errorMessage.set(`Could not load ${this.TAB_LABELS[tab]}. Please try again.`);
              return EMPTY;
            }),
            finalize(() => this.loading.set(false))
          );

        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe();

      this.searchRequests$
        .pipe(
          debounceTime(400),
          distinctUntilChanged()//,
          // takeUntilDestroyed()
        )
        .subscribe(() => {
          this.resetCurrentPage();
          this.loadPage();
        });

      this.loadPage();
  }

  loadLanguages(): void {
    this.languageService.getLanguages()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: languages => {
          const languageMap = Object.fromEntries(
            languages.map(language => [language.code, language.englishName])
          );

          this.languagesNames.set(languageMap);
        },
        error: error => console.log('Failed to retrieve languages', error)
      })
  }

  getLanguageName(code: string): string {
    return this.languagesNames()[code] ?? code;
  }

  setTab(tab: LearningTab): void {
    if (this.activeTab() === tab) {
      return;
    }

    this.resetCurrentPage();
    this.activeTab.set(tab);
    this.searchQuery.set('');

    if (tab === 'groups') {
      this.sortBy.set('LAST_STUDIED');
    }

    this.loadPage();
  }

  onSearch(value: string): void {
    this.searchQuery.set(value);
    // this.currentPage.set(1);
    this.searchRequests$.next(value.trim());
    console.log(value.trim());
  }

  retry(): void {
    this.loadPage();
  }

  startQuiz(group: GroupResponse): void {
      this.openQuizSettingsDialog(group, settings => {
        this.quizService.startQuiz(group.id, {
          studyDirection: settings.studyDirection,
          questionLimit: settings.cardLimit
        } as StartQuizRequest).subscribe({
          next: response => {
            this.router.navigate([
              '/groups',
              group.id,
              'sessions',
              response.sessionId,
              'quiz'
            ]);
          },
          error: error => {
            console.error('Failed to start quiz.', error);
          }
        });
      });
  }

  continueQuiz(groupId: number, sessionId: number): void {
    this.router.navigate(['/groups', groupId, 'sessions', sessionId, 'quiz']);
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages() || page === this.currentPage()) {
      return;
    }

    const tab = this.activeTab();

    switch (tab) {
      case 'groups':
        this.groupPage.set(page);
        break;
      case 'learning-materials':
        this.learningMaterialPage.set(page);
        break;
      default: {
        const exhaustiveCheck: never = tab;
        break;
      }
    }

    this.loadPage();
  }

  previousPage(): void {
    this.goToPage(this.currentPage() - 1);
  }

  nextPage(): void {
    this.goToPage(this.currentPage() + 1);
  }

  onSortChange(value: string): void {
    console.log("TEST");
    console.log(value);

    const allowedSorts: GroupSortOption[] = [
      'LAST_STUDIED',
      'NAME',
      'VISIBILITY',
      'LANGUAGE_PAIR'
    ];

    if (!allowedSorts.includes(value as GroupSortOption)) {
      return;
    }

    this.sortBy.set(value as GroupSortOption);
    this.groupPage.set(0);
    this.loadPage();
  }

  deleteLearningMaterial(learningMaterial: LearningMaterialResponse) {
    const languagePair = `${this.getLanguageName(learningMaterial.learningLanguageCode)} → ` + 
      `${this.getLanguageName(learningMaterial.nativeLanguageCode)}`;

      const dialogRef = this.dialog.open(
        DeleteLearningMaterialDialogComponent,
        {
          width: '850px',
          maxWidth: '95vw',
          autoFocus: false,
          restoreFocus: true,
          data: {
            languagePair,
            flashcardCount: learningMaterial.flashcardCount
          }
        }
      );

      dialogRef.afterClosed().subscribe(confirmed => {        
        if (!confirmed) {
          return;
        }

        this.learningMaterialService.delete(learningMaterial.id)
          .subscribe({
            next: () => {
              this.snackBar.open(
                'Learning material deleted successfully',
                'Close',
                {
                  duration: 3000
                }
              );

              this.loadPage();
            },
            error: () => {
              this.snackBar.open(
                'Could not delete learning material. Please try again.',
                'Close',
                {
                  duration: 4000
                }
              );
            }
          });
      });
  }

  openImportDialog(learningMaterial: LearningMaterialResponse): void {
    // TODO: implement. Open your import dialog and pass the selected material.
  }

  retryLearningMaterial(id: number): void {
    // TODO: implement. Call your backend retry endpoint.
  }

  generateLearningMaterial(id: number): void {
    // TODO: implement. Call your backend generation endpoint.
  }

  // TODO: implement how to avoid overlapping audio sound when press multiple times play button
  playVoice(audioUrl: string): void {
    const audio = new Audio(audioUrl);
    audio.play().catch(error => 
      console.error('Could not play learning material audio', error)
    );
  }

  private openQuizSettingsDialog(
      group: GroupResponse,
      onConfirm: (settings: QuizSettings) => void
    ) {
      const dialogRef = this.dialog.open(QuizSettingsDialogComponent, {
        width: '420px',
        maxWidth: '95vw',
        data: {
          nativeLanguage: group.nativeLanguageCode,
          learningLanguage: group.learningLanguageCode,
          nativeToLearningQuestionCount: group.nativeToLearningQuestionCount,
          nativeToLearningAnswerCount: group.nativeToLearningAnswerCount,
          learningToNativeQuestionCount: group.learningToNativeQuestionCount,
          learningToNativeAnswerCount: group.learningToNativeAnswerCount
        } as QuizSettingsDialogData
      });
  
      dialogRef.afterClosed().subscribe(settings => {
        if (settings) {
          onConfirm(settings);
        }
      });
    }

  private loadPage(): void {
    this.loadRequests$.next();
  }

  private getGroups() {
    return this.groupService.getAll(
      this.groupPage(),
      this.pageSize,
      this.searchQuery(),
      this.sortBy()
    );
  }

  private getLearningMaterials() {
    return this.learningMaterialService.getAll(
      this.learningMaterialPage(),
      this.pageSize,
      this.searchQuery()
    )
  }

  private resetCurrentPage(): void {
    const tab = this.activeTab();

    switch (tab) {
      case 'groups':
        this.groupPage.set(0);
        break;
      case 'learning-materials':
        this.learningMaterialPage.set(0);
        break;
      default: {
        const exhaustiveCheck: never = tab;
        break;
      }
    }
  }
}
