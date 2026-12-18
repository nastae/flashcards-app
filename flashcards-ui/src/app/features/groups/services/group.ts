import { PageResponse } from './../../../shared/models/page-response.model';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { GroupRequest } from '../models/group-request';
import { catchError, EMPTY, Observable } from 'rxjs';
import { GroupResponse } from '../models/group-response';
import { GroupSortOption } from '../../my-learning/models/group-sort-option.type';

@Injectable({
  providedIn: 'root',
})
export class Group {

  private apiUrl = "http://localhost:8080/api/groups"

  constructor(private http: HttpClient) {}

  createGroup(request: GroupRequest): Observable<GroupResponse> {
    return this.http.post<GroupResponse>(this.apiUrl, request);
  }

  getAll(
    page: number = 0,
    size: number = 9,
    search: string = '',
    sortBy: GroupSortOption = 'LAST_STUDIED'
  ): Observable<PageResponse<GroupResponse>> {
    const params = this.createParams(page, size, search, sortBy);
    return this.http.get<PageResponse<GroupResponse>>(this.apiUrl, { params });
  }

  getById(id: number): Observable<GroupResponse> {
    return this.http.get<GroupResponse>(`${this.apiUrl}/${id}`);
  }

  update(id: string, request: GroupRequest): Observable<GroupResponse> {
    return this.http.put<GroupResponse>(`${this.apiUrl}/${id}`, request);
  }

  updateLastStudiedAt(groupId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/${groupId}/last-studied`,
      {}
    );
  }

  updateLastStudiedAtSafely(groupId: number): Observable<void> {
    return this.updateLastStudiedAt(groupId)
      .pipe(
        catchError(error => {
          console.error('Could not update last studied date', error);
          return EMPTY;
        })
      );
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  private createParams(page: number, size: number, search: string, sortBy: string): HttpParams {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('search', search)
      .set('sortBy', sortBy);

    return params;
  }
}
