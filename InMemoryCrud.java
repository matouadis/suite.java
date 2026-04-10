package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


public class Location extends Entite {

    private final Long vehiculeId;
    private final Long conducteurId;
    private final LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean terminee;

    public Location(Long id, Long vehiculeId, Long conducteurId, LocalDate dateDebut) {
        super(id);
        if (vehiculeId == null || vehiculeId <= 0) {
            throw new IllegalArgumentException(
                "vehiculeId invalide pour la location id=" + id
            );
        }
        if (conducteurId == null || conducteurId <= 0) {
            throw new IllegalArgumentException(
                "conducteurId invalide pour la location id=" + id
            );
        }
        if (dateDebut == null) {
            throw new IllegalArgumentException(
                "La date de début ne peut pas être null. Id=" + id
            );
        }
        this.vehiculeId   = vehiculeId;
        this.conducteurId = conducteurId;
        this.dateDebut    = dateDebut;
        this.dateFin      = null;
        this.terminee     = false;
    }


    public void terminer(LocalDate fin) {
        if (terminee) {
            throw new IllegalStateException(
                "La location id=" + getId() + " est déjà terminée."
            );
        }
        if (fin == null) {
            throw new IllegalArgumentException(
                "La date de fin ne peut pas être null. Location id=" + getId()
            );
        }
        if (fin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                "La date de fin (" + fin + ") ne peut pas être antérieure "
                + "à la date de début (" + dateDebut + ")."
            );
        }
        this.dateFin   = fin;
        this.terminee  = true;
    }


    public long dureeJours() {
        LocalDate fin = (dateFin != null) ? dateFin : LocalDate.now();
        return ChronoUnit.DAYS.between(dateDebut, fin);
    }

    @Override
    public void afficher() {
        System.out.println("=== Location ===");
        System.out.println("  ID            : " + getId());
        System.out.println("  Véhicule id   : " + vehiculeId);
        System.out.println("  Conducteur id : " + conducteurId);
        System.out.println("  Début         : " + dateDebut);
        System.out.println("  Fin           : " + (dateFin != null ? dateFin : "en cours"));
        System.out.println("  Durée         : " + dureeJours() + " jour(s)");
        System.out.println("  Terminée      : " + terminee);
    }

    public Long getVehiculeId()   { return vehiculeId; }
    public Long getConducteurId() { return conducteurId; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin()   { return dateFin; }
    public boolean isTerminee()     { return terminee; }
}
