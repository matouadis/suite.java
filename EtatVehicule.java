package model;


public class Conducteur extends Entite {

    private final String nom;
    private final String prenom;
    private final String numeroPermis;
    private final int anneeNaissance;

    public Conducteur(Long id, String nom, String prenom,
                      String numeroPermis, int anneeNaissance) {
        super(id);
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                "Le nom du conducteur ne peut pas être vide. Id=" + id
            );
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException(
                "Le prénom du conducteur ne peut pas être vide. Id=" + id
            );
        }
        if (numeroPermis == null || numeroPermis.isBlank()) {
            throw new IllegalArgumentException(
                "Le numéro de permis ne peut pas être vide. Id=" + id
            );
        }
        if (anneeNaissance < 1900 || anneeNaissance > 2010) {
            throw new IllegalArgumentException(
                "Année de naissance invalide : " + anneeNaissance
            );
        }
        this.nom           = nom;
        this.prenom        = prenom;
        this.numeroPermis  = numeroPermis;
        this.anneeNaissance = anneeNaissance;
    }

    @Override
    public void afficher() {
        System.out.println("=== Conducteur ===");
        System.out.println("  ID            : " + getId());
        System.out.println("  Nom           : " + nom + " " + prenom);
        System.out.println("  N° Permis     : " + numeroPermis);
        System.out.println("  Né en         : " + anneeNaissance);
    }

    public String getNom()          { return nom; }
    public String getPrenom()       { return prenom; }
    public String getNumeroPermis() { return numeroPermis; }
    public int getAnneeNaissance()  { return anneeNaissance; }
}
