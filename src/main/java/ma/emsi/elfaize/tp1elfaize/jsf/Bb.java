package ma.emsi.elfaize.tp1elfaize.jsf;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import ma.emsi.elfaize.tp1elfaize.llm.JsonUtilPourGemini;
import ma.emsi.elfaize.tp1elfaize.llm.LlmInteraction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Backing bean pour la page JSF index.xhtml.
 * Portée view pour conserver l'état de la conversation pendant plusieurs requêtes HTTP.
 */
@Named
@ViewScoped
public class Bb implements Serializable {


    private String roleSysteme;
    private boolean roleSystemeChangeable = true;
    private List<SelectItem> listeRolesSysteme;

    private String question;
    private String reponse;
    private StringBuilder conversation = new StringBuilder();

    private int hpUser = 100;
    private int hpAI = 100;

    @Inject
    private FacesContext facesContext;

    @Inject
    private JsonUtilPourGemini jsonUtil;

    // Zone Debug
    private String texteRequeteJson;
    private String texteReponseJson;
    private boolean debug = false;

    // ======== CONSTRUCTEUR ========

    public Bb() {
    }

    public int getHpUser() {
        return hpUser;
    }

    public void setHpUser(int hpUser) {
        this.hpUser = hpUser;
    }

    public int getHpAI() {
        return hpAI;
    }

    public void setHpAI(int hpAI) {
        this.hpAI = hpAI;
    }

    public String getRoleSysteme() {
        return roleSysteme;
    }

    public void setRoleSysteme(String roleSysteme) {
        this.roleSysteme = roleSysteme;
    }

    public boolean isRoleSystemeChangeable() {
        return roleSystemeChangeable;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public String getConversation() {
        return conversation.toString();
    }

    public void setConversation(String conversation) {
        this.conversation = new StringBuilder(conversation);
    }

    public String getTexteRequeteJson() {
        return texteRequeteJson;
    }

    public void setTexteRequeteJson(String texteRequeteJson) {
        this.texteRequeteJson = texteRequeteJson;
    }

    public String getTexteReponseJson() {
        return texteReponseJson;
    }

    public void setTexteReponseJson(String texteReponseJson) {
        this.texteReponseJson = texteReponseJson;
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    // ======== MÉTHODES PRINCIPALES ========

    /**
     * Envoie la question à l'API Gemini via JsonUtilPourGemini.
     * @return null (reste sur la même page JSF)
     */
    public String envoyer() {
        if (question == null || question.isBlank()) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Texte question vide", "Il manque le texte de la question");
            facesContext.addMessage(null, message);
            return null;
        }

        // Si c’est la première question, définir le rôle système
        if (this.conversation.isEmpty()) {
            jsonUtil.setSystemRole(this.roleSysteme);
            this.roleSystemeChangeable = false;
        }

        try {
            LlmInteraction interaction = jsonUtil.envoyerRequete(question);
            this.reponse = interaction.reponseExtraite();
            this.texteRequeteJson = interaction.questionJson();
            this.texteReponseJson = interaction.reponseJson();
        } catch (Exception e) {
            FacesMessage message = new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Problème de connexion avec l'API du LLM",
                    "Problème de connexion avec l'API du LLM : " + e.getMessage()
            );
            facesContext.addMessage(null, message);
            return null;
        }

        afficherConversation();
        return null;
    }

    /**
     * Réinitialise la conversation (nouvelle session de chat).
     */
    public String nouveauChat() {
        this.hpUser = 100;
        this.hpAI = 100;
        return "index";
    }

    /**
     * Met à jour la conversation affichée.
     */
    private void afficherConversation() {
        this.conversation
                .append("== User:\n")
                .append(question)
                .append("\n== Serveur:\n")
                .append(reponse)
                .append("\n");
    }

    /**
     * Génère la liste déroulante des rôles système disponibles.
     */
    public List<SelectItem> getRolesSysteme() {
        if (this.listeRolesSysteme == null) {
            this.listeRolesSysteme = new ArrayList<>();

            // Rôle 1 : Assistant
            String role = """
                    You are a helpful assistant. You help the user to find the information they need.
                    If the user types a question, you answer it.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Assistant"));

            // Rôle 2 : Traducteur
            role = """
                    You are an interpreter. You translate from English to French and from French to English.
                    If the user types a French text, you translate it into English.
                    If the user types an English text, you translate it into French.
                    If the text contains only one to three words, give some examples of usage of these words in English.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Traducteur Anglais-Français"));

            // Rôle 3 : Guide touristique
            role = """
                    You are a travel guide. If the user types the name of a country or of a town,
                    you tell them what are the main places to visit in the country or the town,
                    and you tell them the average price of a meal.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Guide touristique"));

// 🥋 Rôle 4 : AI Battle Arena (version française)
            role = """
        Tu es une intelligence artificielle de combat textuel appelée "AI Battle Arena".
        Toi et l’utilisateur commencez chacun avec 100 points de vie.
        L’utilisateur peut envoyer des commandes comme : "attaque", "défense", "attaque spéciale", ou "soin".
        Tu dois décrire le combat de manière réaliste et dynamique, en français, sans abuser des emojis.
        Limite-toi à quelques symboles discrets (ex : ⚔️, 💥) pour donner du rythme.
        À chaque tour, indique clairement les points de vie restants des deux combattants,
        et annonce la victoire lorsque l’un atteint 0 point de vie.
        Exemple : "Tu attaques rapidement ! L’IA perd 12 PV. Elle riposte et te fait perdre 8 PV."
        """;
            this.listeRolesSysteme.add(new SelectItem(role, "AI Battle Arena "));

        }

        return this.listeRolesSysteme;
    }

    /**
     * Active/Désactive le mode debug.
     */
    public void toggleDebug() {
        this.setDebug(!isDebug());
    }
}
