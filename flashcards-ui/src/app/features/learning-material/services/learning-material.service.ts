import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { CreateLearningMaterialRequest } from '../models/create-learning-material-request';
import { Observable } from 'rxjs';
import { LearningMaterialResponse } from '../models/learning-material-response';

@Injectable({
  providedIn: 'root',
})
export class LearningMaterialService {

  private readonly apiUrl = 'http://localhost:8080/api/learning-materials';

  private readonly http = inject(HttpClient);

  createLearningMaterial(
    request: CreateLearningMaterialRequest
  ): Observable<LearningMaterialResponse> {
    return this.http.post<LearningMaterialResponse>(
      this.apiUrl,
      request
    );
  }
}
