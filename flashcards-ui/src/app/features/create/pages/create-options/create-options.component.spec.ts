import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateOptionsComponent } from './create-options.component';

describe('CreateOptionsComponent', () => {
  let component: CreateOptionsComponent;
  let fixture: ComponentFixture<CreateOptionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateOptionsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateOptionsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
