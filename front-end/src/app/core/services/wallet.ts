import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, switchMap, tap } from 'rxjs';
import {
  DepositRequest,
  PageResponse,
  TransactionResponse,
  TransferRequest,
  WalletResponse,
} from '../models/bank.model';

@Injectable({
  providedIn: 'root',
})
export class WalletService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/v1/wallets';

  wallet = signal<WalletResponse | null>(null);
  transactions = signal<TransactionResponse[]>([]);
  totalTransactions = signal<number>(0);

  loadMyWallet(): Observable<WalletResponse> {
    return this.http.get<WalletResponse>(`${this.apiUrl}/me`).pipe(
      tap((data) => this.wallet.set(data))
    );
  }

  loadTransactions(page = 0, size = 10): Observable<PageResponse<TransactionResponse>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http
      .get<PageResponse<TransactionResponse>>(`${this.apiUrl}/transactions`, { params })
      .pipe(
        tap((pageData) => {
          this.transactions.set(pageData.content);
          this.totalTransactions.set(pageData.totalElements);
        })
      );
  }

  deposit(request: DepositRequest): Observable<PageResponse<TransactionResponse>> {
    return this.http.post<WalletResponse>(`${this.apiUrl}/deposit`, request).pipe(
      tap((updatedWallet) => this.wallet.set(updatedWallet)),
      switchMap(() => this.loadTransactions(0, 10))
    );
  }

  transfer(request: TransferRequest): Observable<PageResponse<TransactionResponse>> {
    return this.http.post<TransactionResponse>(`${this.apiUrl}/transfer`, request).pipe(
      switchMap(() => this.loadMyWallet()),
      switchMap(() => this.loadTransactions(0, 10))
    );
  }
}
