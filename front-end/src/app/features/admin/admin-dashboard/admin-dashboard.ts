import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AdminService } from '../../../core/services/admin.service';
import { AuthService } from '../../../core/services/auth.service';
import { WalletResponse } from '../../../core/models/bank.model';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './admin-dashboard.html',
})
export class AdminDashboardComponent implements OnInit {
  public adminService = inject(AdminService);
  private authService = inject(AuthService);
  private router = inject(Router);

  isLoading = signal(true);
  errorMessage = signal<string | null>(null);

  // Inspection de portefeuille utilisateur
  searchEmail = '';
  isSearching = signal(false);
  inspectedWallet = signal<WalletResponse | null>(null);
  searchError = signal<string | null>(null);

  ngOnInit(): void {
    this.loadPage(0);
  }

  loadPage(page: number): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.adminService.loadAllTransactions(page, 20).subscribe({
      next: () => this.isLoading.set(false),
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(
          err.status === 403
            ? 'Accès refusé : rôle ADMIN ou AUDITOR requis.'
            : err.error?.message || 'Erreur lors du chargement du registre système.'
        );
      },
    });
  }

  onInspectWallet(): void {
    if (!this.searchEmail.trim()) return;

    this.isSearching.set(true);
    this.searchError.set(null);
    this.inspectedWallet.set(null);

    this.adminService.inspectUserWallet(this.searchEmail).subscribe({
      next: (wallet) => {
        this.isSearching.set(false);
        this.inspectedWallet.set(wallet);
      },
      error: (err) => {
        this.isSearching.set(false);
        this.searchError.set(
          err.error?.message || `Aucun portefeuille trouvé pour "${this.searchEmail}".`
        );
      },
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
