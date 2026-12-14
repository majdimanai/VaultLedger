import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

// Vigile 1 : Vérifie juste que l'utilisateur est connecté
export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true; // Accès autorisé
  }

  return router.createUrlTree(['/login']); // Redirige vers /login
};

// Vigile 2 : Vérifie que l'utilisateur est ADMIN ou AUDITOR
export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuditorOrAdmin()) {
    return true; // Accès autorisé
  }

  return router.createUrlTree(['/dashboard']); // Un USER normal est renvoyé vers son dashboard
};
