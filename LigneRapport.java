package model;

import java.time.LocalDate;

public class Entretien extends Entite {

    private final Long vehiculeId;
    private final LocalDate date;
    private final String description;
    private final double cout;

    public Entretien(Long id, Long vehiculeId, LocalDate date,
                     String description, double cout) {
        super(id);
        if (vehiculeId == null || vehiculeId <= 0) {
            throw new IllegalArgumentException(
                "vehiculeId invalide pour l'entretien id=" + id
            );
        }
        if (date == null) {
            throw new IllegalArgumentException(
                "La date d'entretien ne peut pas être null. Id=" + id
            );
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                "La description de l'entretien ne peut pas être vide. Id=" + id
            );
        }
        if (cout < 0) {
            throw new IllegalArgumentException(
                "Le coût d'entretien ne peut pas être négatif. Reçu : " + cout
            );
        }
        this.vehiculeId  = vehiculeId;
        this.date        = date;
        this.description = description;
        this.cout        = cout;
    }

    @Override
    public void afficher() {
        System.out.println("=== Entretien ===");
        System.out.println("  ID            : " + getId());
        System.out.println("  Véhicule id   : " + vehiculeId);
        System.out.println("  Date          : " + date);
        System.out.println("  Description   : " + description);
        System.out.printf ("  Coût          : %.2f €%n", cout);
    }

    public Long getVehiculeId()   { return vehiculeId; }
    public LocalDate getDate()    { return date; }
    public String getDescription(){ return description; }
    public double getCout()       { return cout; }
}
