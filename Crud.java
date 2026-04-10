package model;


public record LigneRapport(String immat, String marque, EtatVehicule etat, int km) {

    // Validation compacte
    public LigneRapport {
        if (immat == null || immat.isBlank()) {
            throw new IllegalArgumentException("Immatriculation vide dans LigneRapport.");
        }
        if (km < 0) {
            throw new IllegalArgumentException("Kilométrage négatif dans LigneRapport.");
        }
    }

    public void afficher() {
        System.out.printf("  %-12s | %-15s | %-15s | %6d km%n",
            immat, marque, etat, km);
    }
}
