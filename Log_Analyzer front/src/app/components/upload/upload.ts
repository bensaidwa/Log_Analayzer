import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ParsedLog } from '../../models/logs';

@Injectable({
  providedIn: 'root'
})
export class UploadService {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  uploadFiles(files: File[]): Observable<ParsedLog[]> {
    const formData = new FormData();
    files.forEach(file => formData.append('files', file));

    return this.http.post<ParsedLog[]>(`${this.baseUrl}/files/upload`, formData)
      .pipe(
        catchError(this.handleError)
      );
  }

  getLogs(): Observable<ParsedLog[]> {
    return this.http.get<ParsedLog[]>(`${this.baseUrl}/logs`)
      .pipe(
        catchError(this.handleError)
      );
  }

  private handleError(error: HttpErrorResponse) {
    console.error('Backend returned error:', error);
    let msg = 'Erreur inconnue';
    if (error.error && typeof error.error === 'object' && error.error.error) {
      msg = error.error.error;
    } else if (error.message) {
      msg = error.message;
    }
    return throwError(() => new Error(msg));
  }
}
