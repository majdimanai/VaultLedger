import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {ChatService} from '../../core/services/chat.service';


interface ChatMessage {
  role: 'user' | 'bot';
  text: string;
}

@Component({
  selector: 'app-chat-widget',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chat-widget.component.html',
})
export class ChatWidgetComponent {
  private readonly chatService = inject(ChatService);

  isOpen = signal(false);
  isLoading = signal(false);
  userInput = '';

  messages = signal<ChatMessage[]>([
    {
      role: 'bot',
      text: 'Bonjour ! Je suis VaultBot, ton assistant financier. Pose-moi une question sur ton solde ou tes dernières transactions.',
    },
  ]);

  quickQuestions = [
    'Quel est mon solde actuel ?',
    'Résume mes dernières transactions',
    'Comment fonctionne le séquestre (Escrow) ?',
  ];

  toggleChat(): void {
    this.isOpen.update((v) => !v);
  }

  send(text?: string): void {
    const content = (text ?? this.userInput).trim();
    if (!content || this.isLoading()) return;

    this.messages.update((msgs) => [...msgs, { role: 'user', text: content }]);
    this.userInput = '';
    this.isLoading.set(true);

    this.chatService.sendMessage(content).subscribe({
      next: (res) => {
        this.messages.update((msgs) => [...msgs, { role: 'bot', text: res.reply }]);
        this.isLoading.set(false);
      },
      error: () => {
        this.messages.update((msgs) => [
          ...msgs,
          { role: 'bot', text: 'Désolé, une erreur est survenue. Vérifie que le backend est bien lancé.' },
        ]);
        this.isLoading.set(false);
      },
    });
  }
}
