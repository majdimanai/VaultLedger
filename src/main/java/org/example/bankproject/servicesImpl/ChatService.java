package org.example.bankproject.servicesImpl;

import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.dto.WalletResponse;
import org.example.bankproject.services.WalletService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final WalletService walletService;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.api.model}")
    private String model;

    private final RestClient restClient = RestClient.create();

    @SuppressWarnings("unchecked")
    public String askAssistant(String userEmail, String userMessage) {
        WalletResponse wallet = walletService.getMyWallet(userEmail);
        Page<TransactionResponse> txPage = walletService.getTransactionHistory(userEmail, PageRequest.of(0, 10));

        StringBuilder context = new StringBuilder();
        context.append("Tu es VaultBot, l'assistant financier intelligent de l'application bancaire VaultLedger. ");
        context.append("Réponds de manière claire, concise et professionnelle en français (ou dans la langue de l'utilisateur). ");
        context.append("Voici les données en temps réel du client connecté :\n");
        context.append("- Email : ").append(wallet.ownerEmail()).append("\n");
        context.append("- Solde actuel : ").append(wallet.balance()).append(" ").append(wallet.currency()).append("\n");
        context.append("- 10 dernières transactions :\n");

        if (txPage.isEmpty()) {
            context.append("  Aucune transaction enregistrée pour le moment.\n");
        } else {
            for (TransactionResponse tx : txPage.getContent()) {
                context.append("  * ")
                        .append(tx.type()).append(" (").append(tx.direction()).append(") : ")
                        .append(tx.amount()).append(" ")
                        .append(wallet.currency())
                        .append(" | Contrepartie : ").append(tx.counterparty())
                        .append(tx.description() != null && !tx.description().isBlank() ? " | " + tx.description() : "")
                        .append("\n");
            }
        }

        context.append("\nRègle importante : ne révèle jamais de données d'autres utilisateurs et ne prétends pas exécuter une transaction directement (invite l'utilisateur à utiliser les boutons Déposer, Transférer ou Séquestre du Dashboard).");

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", context.toString()),
                        Map.of("role", "user", "content", userMessage)
                ),
                "temperature", 0.4,
                "max_tokens", 500
        );

        Map<String, Object> response = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (response == null || !response.containsKey("choices")) {
            return "Désolé, je n'ai pas pu obtenir de réponse pour le moment.";
        }

        Object rawChoices = response.get("choices");
        if (!(rawChoices instanceof List<?> choices) || choices.isEmpty()) {
            return "Désolé, aucune réponse générée.";
        }

        Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");
        return String.valueOf(message.get("content"));

    }
}
