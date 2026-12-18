package modeles;

import java.time.LocalDateTime;
import java.util.Objects;

public class Message {
    private final int id;
    private final int expediteurId;
    private final int destinataireId;
    private final String contenu;
    private final LocalDateTime dateEnvoi;
    private boolean lu;

    public Message(int id, int expediteurId, int destinataireId, String contenu,
            LocalDateTime dateEnvoi) {
        if (id <= 0 || expediteurId <= 0 || destinataireId <= 0) {
            throw new IllegalArgumentException("Les identifiants doivent etre positifs.");
        }
        if (expediteurId == destinataireId) {
            throw new IllegalArgumentException("Un utilisateur ne peut pas s'envoyer un message.");
        }
        Objects.requireNonNull(contenu, "Le contenu est obligatoire.");
        if (contenu.trim().isEmpty()) {
            throw new IllegalArgumentException("Le contenu est obligatoire.");
        }
        this.id = id;
        this.expediteurId = expediteurId;
        this.destinataireId = destinataireId;
        this.contenu = contenu.trim();
        this.dateEnvoi = Objects.requireNonNull(dateEnvoi);
    }

    public int getId() {
        return id;
    }

    public int getExpediteurId() {
        return expediteurId;
    }

    public int getDestinataireId() {
        return destinataireId;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public boolean estLu() {
        return lu;
    }

    public void marquerCommeLu() {
        lu = true;
    }

    @Override
    public String toString() {
        return "Message #" + id + " de " + expediteurId + " vers " + destinataireId
                + " (" + dateEnvoi + ") : " + contenu + (lu ? " [lu]" : " [non lu]");
    }
}
