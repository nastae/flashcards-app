import { TestBed } from '@angular/core/testing';

import { LearningMaterialService } from './learning-material.service';

describe('LearningMaterialService', () => {
  let service: LearningMaterialService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LearningMaterialService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
