import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, switchMap } from 'rxjs';
import { EscrowRequest, PageResponse, TransactionResponse } from '../models/bank.model';
import {WalletService} from './wallet';


@Injectable({
  providedIn: 'root',
})
export class EscrowService {
  private http = inject(HttpClient);
  private walletService = inject(WalletService);
  private readonly apiUrl = 'http://localhost:8080/api/v1/escrow';

  holdFunds(request: EscrowRequest): Observable<PageResponse<TransactionResponse>> {
    return this.http.post<TransactionResponse>(`${this.apiUrl}/hold`, request).pipe(
      switchMap(() => this.walletService.loadMyWallet()),
      switchMap(() => this.walletService.loadTransactions(0, 10))
    );
  }

  releaseFunds(transactionId: number): Observable<PageResponse<TransactionResponse>> {
    return this.http
      .post<TransactionResponse>(`${this.apiUrl}/${transactionId}/release`, {})
      .pipe(
        switchMap(() => this.walletService.loadMyWallet()),
        switchMap(() => this.walletService.loadTransactions(0, 10))
      );
  }

  cancelEscrow(transactionId: number): Observable<PageResponse<TransactionResponse>> {
    return this.http
      .post<TransactionResponse>(`${this.apiUrl}/${transactionId}/cancel`, {})
      .pipe(
        switchMap(() => this.walletService.loadMyWallet()),
        switchMap(() => this.walletService.loadTransactions(0, 10))
      );
  }
}
