import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatRipple } from '@angular/material/core';
import { GroupsRoutingModule } from '../../../groups/groups-routing-module';

@Component({
  selector: 'app-create-options',
  imports: [MatIconModule, MatRipple, GroupsRoutingModule],
  templateUrl: './create-options.component.html',
  styleUrl: './create-options.component.scss',
})
export class CreateOptionsComponent {
  readonly learningMaterialRoute = ['/learning-materials/create'];
  readonly groupRoute = ['/groups/create']
}
