import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { CreateLearningMaterialRequest } from '../models/create-learning-material-request';
import { Observable } from 'rxjs';
import { LearningMaterialResponse } from '../models/learning-material-response';
import { PageResponse } from '../../../shared/models/page-response.model';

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

  getAll(
    page: number = 0,
    size: number = 9,
    search: string = ''
  ): Observable<PageResponse<LearningMaterialResponse>> {
    const params = this.createParams(page, size, search);
    return this.http.get<PageResponse<LearningMaterialResponse>>(
      this.apiUrl,
      { params }
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  private createParams(page: number, size: number, search: string): HttpParams {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('search', search);

    return params;
  }
}
