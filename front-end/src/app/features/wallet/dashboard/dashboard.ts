import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

import { EscrowService } from '../../../core/services/escrow.service';
import {WalletService} from '../../../core/services/wallet';
import {ChatWidgetComponent} from '../../chat-widget/chat-widget.component';



@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule,ChatWidgetComponent],
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private authService = inject(AuthService);
  public walletService = inject(WalletService);
  private escrowService = inject(EscrowService);
  private router = inject(Router);

  isLoading = signal(true);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  // État des modales
  activeModal = signal<'DEPOSIT' | 'TRANSFER' | 'ESCROW' | null>(null);
  isSubmitting = signal(false);
  modalError = signal<string | null>(null);

  // Action sur une ligne transaction (Release / Cancel Escrow)
  processingTxId = signal<number | null>(null);
  resolvedEscrows = signal<Record<number, 'RELEASED' | 'CANCELLED'>>({});

  // Champs formulaires
  depositAmount: number | null = null;

  transferEmail = '';
  transferAmount: number | null = null;
  transferDescription = '';

  escrowEmail = '';
  escrowAmount: number | null = null;
  escrowDescription = '';

  ngOnInit(): void {
    this.refreshDashboard();
  }

  refreshDashboard(): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.walletService.loadMyWallet().subscribe({
      next: () => {
        this.walletService.loadTransactions(0, 10).subscribe({
          next: () => this.isLoading.set(false),
          error: () => {
            this.isLoading.set(false);
            this.errorMessage.set('Impossible de charger l’historique des transactions.');
          },
        });
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(
          err.error?.message || 'Erreur lors du chargement de votre portefeuille.'
        );
      },
    });
  }

  openModal(type: 'DEPOSIT' | 'TRANSFER' | 'ESCROW'): void {
    this.modalError.set(null);
    this.depositAmount = null;
    this.transferEmail = '';
    this.transferAmount = null;
    this.transferDescription = '';
    this.escrowEmail = '';
    this.escrowAmount = null;
    this.escrowDescription = '';
    this.activeModal.set(type);
  }

  closeModal(): void {
    this.activeModal.set(null);
    this.modalError.set(null);
  }

  submitDeposit(): void {
    if (!this.depositAmount || this.depositAmount <= 0) {
      this.modalError.set('Veuillez entrer un montant valide supérieur à 0.');
      return;
    }

    this.isSubmitting.set(true);
    this.modalError.set(null);

    this.walletService.deposit({ ammount: this.depositAmount }).subscribe({
      next: () => {
        this.isSubmitting.set(false);
        this.closeModal();
        this.showSuccess('Dépôt effectué avec succès.');
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.modalError.set(err.error?.message || 'Erreur lors du dépôt.');
      },
    });
  }

  submitTransfer(): void {
    if (!this.transferEmail || !this.transferAmount || this.transferAmount <= 0) {
      this.modalError.set('Veuillez renseigner un email destinataire et un montant valide.');
      return;
    }

    this.isSubmitting.set(true);
    this.modalError.set(null);

    this.walletService
      .transfer({
        receiverEmail: this.transferEmail,
        ammount: this.transferAmount,
        description: this.transferDescription,
      })
      .subscribe({
        next: () => {
          this.isSubmitting.set(false);
          this.closeModal();
          this.showSuccess('Virement envoyé avec succès.');
        },
        error: (err) => {
          this.isSubmitting.set(false);
          this.modalError.set(err.error?.message || 'Erreur lors du virement.');
        },
      });
  }

  submitEscrowHold(): void {
    if (!this.escrowEmail || !this.escrowAmount || this.escrowAmount <= 0) {
      this.modalError.set('Veuillez renseigner le bénéficiaire et un montant valide.');
      return;
    }

    this.isSubmitting.set(true);
    this.modalError.set(null);

    this.escrowService
      .holdFunds({
        receiverEmail: this.escrowEmail,
        ammount: this.escrowAmount,
        description: this.escrowDescription,
      })
      .subscribe({
        next: () => {
          this.isSubmitting.set(false);
          this.closeModal();
          this.showSuccess('Fonds bloqués sous séquestre (Escrow) avec succès.');
        },
        error: (err) => {
          this.isSubmitting.set(false);
          this.modalError.set(err.error?.message || 'Erreur lors de la création du séquestre.');
        },
      });
  }

  onReleaseEscrow(transactionId: number): void {
    this.processingTxId.set(transactionId);
    this.errorMessage.set(null);

    this.escrowService.releaseFunds(transactionId).subscribe({
      next: () => {
        this.processingTxId.set(null);
        this.resolvedEscrows.update((curr) => ({ ...curr, [transactionId]: 'RELEASED' }));
        this.showSuccess('Fonds du séquestre libérés au bénéficiaire.');
      },
      error: (err) => {
        this.processingTxId.set(null);
        this.errorMessage.set(err.error?.message || 'Impossible de libérer les fonds.');
      },
    });
  }

  onCancelEscrow(transactionId: number): void {
    this.processingTxId.set(transactionId);
    this.errorMessage.set(null);

    this.escrowService.cancelEscrow(transactionId).subscribe({
      next: () => {
        this.processingTxId.set(null);
        this.resolvedEscrows.update((curr) => ({ ...curr, [transactionId]: 'CANCELLED' }));
        this.showSuccess('Séquestre annulé et fonds remboursés.');
      },
      error: (err) => {
        this.processingTxId.set(null);
        this.errorMessage.set(err.error?.message || "Impossible d'annuler le séquestre.");
      },
    });
  }

  private showSuccess(msg: string): void {
    this.successMessage.set(msg);
    setTimeout(() => this.successMessage.set(null), 4000);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
