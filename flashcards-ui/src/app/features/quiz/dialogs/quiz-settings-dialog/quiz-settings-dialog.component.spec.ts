import { ComponentFixture, TestBed } from '@angular/core/testing';

import { QuizSettingsDialogComponent } from './quiz-settings-dialog.component';

describe('QuizSettingsDialogComponent', () => {
  let component: QuizSettingsDialogComponent;
  let fixture: ComponentFixture<QuizSettingsDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [QuizSettingsDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(QuizSettingsDialogComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
