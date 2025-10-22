package ma.emsi.elfaize.tp1elfaize.llm;

/**
 * Record pour stocker les informations échangées avec le LLM Gemini.
 * Contient :
 *  - le JSON de la requête envoyée
 *  - le JSON de la réponse reçue
 *  - la réponse textuelle extraite du JSON
 */
public record LlmInteraction(
        String questionJson,
        String reponseJson,
        String reponseExtraite
) {}
