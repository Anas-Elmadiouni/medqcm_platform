package com.medqcm.backend.service;

import com.medqcm.backend.dto.GeneratedQcmDto;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@Service
public class AiMedicalService {

    private final ChatClient chatClient;

    public AiMedicalService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultOptions(ChatOptions.builder()
                        .model("gemini-3.5-flash-lite"))
                .build();
    }

    public String genererResume(String contenuCours) {
        return chatClient.prompt()
                .system("""
						Vous êtes un assistant pédagogique médical. Rédigez en français un résumé médical
						structuré en Markdown avec les sections points clés, définitions, physiopathologie,
						diagnostic et traitement. Utilisez uniquement les informations présentes dans le cours
						fourni ; signalez les informations absentes plutôt que de les inventer.
						""")
                .user(contenuCours)
                .call()
                .content();
    }

    public List<GeneratedQcmDto> genererQcms(String contenuCours, int nombreQuestions) {
        return chatClient.prompt()
                .system("""
						Vous êtes un enseignant médical. Générez des QCM médicaux de niveau externat à partir
						du seul cours fourni. Retournez un tableau JSON conforme au schéma demandé, avec pour
						chaque QCM un énoncé, exactement quatre propositions, l'index de la bonne réponse
						(entre 0 et 3) et une explication médicale détaillée fondée sur le cours.
						""")
                .user(user -> user.text("""
						Générez exactement {nombreQuestions} QCM à partir de ce cours :

						{contenuCours}
						""")
                        .param("nombreQuestions", nombreQuestions)
                        .param("contenuCours", contenuCours))
                .call()
                .entity(new ParameterizedTypeReference<List<GeneratedQcmDto>>() {});
    }
}
