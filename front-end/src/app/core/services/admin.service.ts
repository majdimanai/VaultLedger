import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { PageResponse, TransactionResponse, WalletResponse } from '../models/bank.model';

@Injectable({
  providedIn: 'root',
})
export class AdminService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/v1/admin';

  systemTransactions = signal<TransactionResponse[]>([]);
  totalSystemTransactions = signal<number>(0);
  currentPage = signal<number>(0);
  totalPages = signal<number>(0);

  loadAllTransactions(page = 0, size = 20): Observable<PageResponse<TransactionResponse>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http
      .get<PageResponse<TransactionResponse>>(`${this.apiUrl}/transactions`, { params })
      .pipe(
        tap((res) => {
          this.systemTransactions.set(res.content);
          this.totalSystemTransactions.set(res.totalElements);
          this.currentPage.set(res.number);
          this.totalPages.set(res.totalPages);
        })
      );
  }

  inspectUserWallet(email: string): Observable<WalletResponse> {
    return this.http.get<WalletResponse>(
      `${this.apiUrl}/users/${encodeURIComponent(email.trim())}/wallet`
    );
  }
}
