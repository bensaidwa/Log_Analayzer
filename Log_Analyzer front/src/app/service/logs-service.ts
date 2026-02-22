import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ParsedLog } from '../models/logs';

@Injectable({
  providedIn: 'root',
})
export class LogsService {
  readonly http: HttpClient = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api';

  getLogs(): Observable<ParsedLog[]> {
    return this.http.get<ParsedLog[]>(`${this.baseUrl}/logs`);
  }

  uploadFiles(files: File[]): Observable<ParsedLog[]> {
    const formData = new FormData();
    files.forEach(file => formData.append('files', file));
    return this.http.post<ParsedLog[]>(`${this.baseUrl}/files/upload`, formData);
  }
}
