package model;


public class Vehicule extends Entite {

    private final String immatriculation;
    private final String marque;
    private int kilometrage;
    private EtatVehicule etat;
    private final int annee;

    public Vehicule(Long id, String immatriculation, String marque, int kilometrage,
                    EtatVehicule etat, int annee) {
        super(id);
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException(
                "L'immatriculation ne peut pas être vide pour le véhicule id=" + id
            );
        }
        if (marque == null || marque.isBlank()) {
            throw new IllegalArgumentException(
                "La marque ne peut pas être vide pour le véhicule id=" + id
            );
        }
        if (kilometrage < 0) {
            throw new IllegalArgumentException(
                "Le kilométrage ne peut pas être négatif. Reçu : " + kilometrage
            );
        }
        if (annee < 1900 || annee > 2100) {
            throw new IllegalArgumentException(
                "L'année doit être comprise entre 1900 et 2100. Reçu : " + annee
            );
        }
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.kilometrage = kilometrage;
        this.etat = (etat != null) ? etat : EtatVehicule.DISPONIBLE;
        this.annee = annee;
    }

    @Override
    public void afficher() {
        System.out.println("=== Véhicule ===");
        System.out.println("  ID            : " + getId());
        System.out.println("  Immatric.     : " + immatriculation);
        System.out.println("  Marque        : " + marque);
        System.out.println("  Année         : " + annee);
        System.out.println("  Kilométrage   : " + kilometrage + " km");
        System.out.println("  État          : " + etat);
    }

    // Getters
    public String getImmatriculation() { return immatriculation; }
    public String getMarque()          { return marque; }
    public int getKilometrage()        { return kilometrage; }
    public EtatVehicule getEtat()      { return etat; }
    public int getAnnee()              { return annee; }

    // Setters
    public void setKilometrage(int km) {
        if (km < 0) throw new IllegalArgumentException("Kilométrage négatif interdit.");
        this.kilometrage = km;
    }
    public void setEtat(EtatVehicule etat) {
        if (etat == null) throw new IllegalArgumentException("L'état ne peut pas être null.");
        this.etat = etat;
    }
}
