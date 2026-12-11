import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateLearningMaterialComponent } from './create-learning-material.component';

describe('CreateLearningMaterialComponent', () => {
  let component: CreateLearningMaterialComponent;
  let fixture: ComponentFixture<CreateLearningMaterialComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateLearningMaterialComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateLearningMaterialComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
