package model;


public abstract class Entite implements Identifiable {

    private final Long id;

    public Entite(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "L'identifiant doit être un entier positif non nul. Reçu : " + id
            );
        }
        this.id = id;
    }

    @Override
    public Long getId() {
        return id;
    }


    public abstract void afficher();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + "]";
    }
}
