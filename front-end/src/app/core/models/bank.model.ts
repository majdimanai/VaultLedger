export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  refreshToken: string;
  email: string;
  role: 'USER' | 'ADMIN' | 'AUDITOR';
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export type Currency = 'EUR' | 'USD' | 'TND' | 'GBP';

export interface WalletResponse {
  walletId: number;
  ownerEmail: string;
  balance: number;
  currency: Currency;
}

export interface DepositRequest {
  ammount: number;
}

export interface TransferRequest {
  receiverEmail: string;
  ammount: number;
  description?: string;
}

export interface EscrowRequest {
  receiverEmail: string;
  ammount: number;
  description?: string;
}

export interface TransactionResponse {
  id: number;
  type: 'DEPOSIT' | 'TRANSFER' | string;
  direction: 'IN' | 'OUT' | string;
  amount: number;
  counterparty: string;
  description: string;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}
