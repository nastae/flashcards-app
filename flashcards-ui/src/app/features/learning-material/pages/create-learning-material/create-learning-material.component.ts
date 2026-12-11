import { Component } from '@angular/core';
import { GroupsRoutingModule } from '../../../groups/groups-routing-module';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatAnchor } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';

@Component({
  selector: 'app-create-learning-material',
  imports: [GroupsRoutingModule, MatIconModule, MatFormFieldModule, MatSelectModule, MatAnchor, MatInputModule],
  templateUrl: './create-learning-material.component.html',
  styleUrl: './create-learning-material.component.scss',
})
export class CreateLearningMaterialComponent {}
