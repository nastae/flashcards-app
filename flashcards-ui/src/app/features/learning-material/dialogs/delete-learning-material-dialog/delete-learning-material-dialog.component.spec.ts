import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeleteLearningMaterialDialogComponent } from './delete-learning-material-dialog.component';

describe('DeleteLearningMaterialDialogComponent', () => {
  let component: DeleteLearningMaterialDialogComponent;
  let fixture: ComponentFixture<DeleteLearningMaterialDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeleteLearningMaterialDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(DeleteLearningMaterialDialogComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
