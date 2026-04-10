package main;

import model.*;
import repo.Crud;
import repo.InMemoryCrud;
import service.LocationService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * ÉTAPE 15 — Scénario final intégral.
 *
 * Quel choix de conception rend le projet le plus "solide" ?
 * La combinaison de TOUS les outils :
 *  - Contrats (Identifiable, Crud<T>, afficher() abstraite) → force les implémentations correctes
 *  - Génériques (InMemoryCrud<T>) → réutilisabilité sans duplication
 *  - Optional (readOpt) → aucun NPE silencieux possible
 *  - Enum (EtatVehicule) → états finis et exhaustifs, impossible de passer une chaîne invalide
 *  - Record (LigneRapport) → DTO immuable, concis, thread-safe
 *  - Streams + lambdas → règles métier composables et lisibles
 * Exemple concret : vehiculesAReviser() combine Predicate<Vehicule> (lambda),
 * Stream.filter, et appelle dureeJours() du record Location — tout s'emboîte
 * sans couplage fort.
 */
public class Main {

    public static void main(String[] args) {

        separator("CRÉATION DES DONNÉES");

        // Repos génériques
        Crud<Vehicule>   vehiculeRepo   = new InMemoryCrud<>();
        Crud<Conducteur> conducteurRepo = new InMemoryCrud<>();
        Crud<Location>   locationRepo   = new InMemoryCrud<>();
        Crud<Entretien>  entretienRepo  = new InMemoryCrud<>();

        // Véhicules
        Vehicule v1 = vehiculeRepo.create(
            new Vehicule(1L, "AB-123-CD", "Renault", 95000, EtatVehicule.DISPONIBLE, 2017));
        Vehicule v2 = vehiculeRepo.create(
            new Vehicule(2L, "EF-456-GH", "Peugeot", 42000, EtatVehicule.DISPONIBLE, 2021));
        Vehicule v3 = vehiculeRepo.create(
            new Vehicule(3L, "IJ-789-KL", "Citroën", 180000, EtatVehicule.DISPONIBLE, 2015));

        // Conducteurs
        Conducteur c1 = conducteurRepo.create(
            new Conducteur(1L, "Dupont", "Alice", "PERM-001", 1990));
        Conducteur c2 = conducteurRepo.create(
            new Conducteur(2L, "Martin", "Bob",   "PERM-002", 1985));

        // Entretiens
        entretienRepo.create(
            new Entretien(1L, 1L, LocalDate.of(2024, 3, 10), "Vidange + filtres", 150.0));
        entretienRepo.create(
            new Entretien(2L, 3L, LocalDate.of(2023, 11, 5), "Révision complète", 480.0));

        // ── ÉTAPE 11 : afficher() sur une liste d'Entite ─────────────────────
        separator("ÉTAPE 11 — afficher() polymorphique sur List<Entite>");

        List<Entite> toutes = Arrays.asList(v1, v2, v3, c1, c2,
            entretienRepo.read(1L), entretienRepo.read(2L));

        for (Entite e : toutes) {
            e.afficher();   // dispatch polymorphique
            System.out.println();
        }

        // ── ÉTAPE 12 : CRUD ───────────────────────────────────────────────────
        separator("ÉTAPE 12 — Opérations CRUD");

        System.out.println(">> findAll véhicules : " + vehiculeRepo.findAll().size() + " véhicule(s)");

        // Update kilométrage
        v1.setKilometrage(96000);
        vehiculeRepo.update(v1);
        System.out.println(">> Kilométrage v1 après update : " + vehiculeRepo.read(1L).getKilometrage());

        // Delete conducteur inexistant → erreur attendue
        try {
            vehiculeRepo.delete(99L);
        } catch (IllegalArgumentException ex) {
            System.out.println(">> Erreur delete attendue : " + ex.getMessage());
        }

        // Create doublon → erreur attendue
        try {
            vehiculeRepo.create(new Vehicule(1L, "XX-000-YY", "Test", 0, EtatVehicule.DISPONIBLE, 2020));
        } catch (IllegalArgumentException ex) {
            System.out.println(">> Erreur create doublon : " + ex.getMessage());
        }

        // ── ÉTAPE 13 : Optional ───────────────────────────────────────────────
        separator("ÉTAPE 13 — Optional : version sûre de read()");

        // 1. orElseThrow
        Vehicule vExistant = vehiculeRepo.readOpt(2L)
            .orElseThrow(() -> new IllegalStateException("Véhicule 2 absent !"));
        System.out.println(">> orElseThrow  → " + vExistant.getMarque());

        // 2. orElse
        String marqueDefaut = vehiculeRepo.readOpt(999L)
            .map(Vehicule::getMarque)
            .orElse("Inconnu (absent)");
        System.out.println(">> orElse       → " + marqueDefaut);

        // 3. ifPresent
        vehiculeRepo.readOpt(3L).ifPresent(v ->
            System.out.println(">> ifPresent    → " + v.getImmatriculation() + " trouvé"));

        // 4. map + orElse (bonus)
        Optional<String> marqueOpt = vehiculeRepo.readOpt(2L).map(Vehicule::getMarque);
        System.out.println(">> map+orElse   → " + marqueOpt.orElse("N/A"));

        // ── ÉTAPE 15 : Locations ──────────────────────────────────────────────
        separator("ÉTAPE 15 — Locations + états véhicule");

        LocationService service = new LocationService(vehiculeRepo, conducteurRepo, locationRepo);

        // Démarrer deux locations
        Location loc1 = service.demarrerLocation(
            1L, 1L, 1L, LocalDate.of(2025, 6, 1));
        Location loc2 = service.demarrerLocation(
            2L, 2L, 2L, LocalDate.of(2025, 7, 15));

        System.out.println(">> Locations actives : " + service.countLocationsActives());
        System.out.println(">> État v1 après démarrage : " + vehiculeRepo.read(1L).getEtat());

        // Terminer la première location
        service.terminerLocation(1L, LocalDate.of(2025, 6, 20));
        System.out.println(">> État v1 après fin      : " + vehiculeRepo.read(1L).getEtat());
        System.out.println(">> Durée loc1 : " + loc1.dureeJours() + " jours");

        // Tenter de terminer deux fois → erreur attendue
        try {
            service.terminerLocation(1L, LocalDate.of(2025, 6, 25));
        } catch (IllegalStateException ex) {
            System.out.println(">> Erreur double fin : " + ex.getMessage());
        }

        // Afficher les locations
        System.out.println();
        locationRepo.findAll().forEach(l -> { l.afficher(); System.out.println(); });

        // ── ÉTAPE 14 : Rapport record ─────────────────────────────────────────
        separator("ÉTAPE 14 — Rapport LigneRapport (record)");

        List<LigneRapport> rapport = service.genererRapport();
        System.out.printf("  %-12s | %-15s | %-15s | %6s%n",
            "IMMAT", "MARQUE", "ÉTAT", "KM");
        System.out.println("  " + "-".repeat(58));
        rapport.forEach(LigneRapport::afficher);

        // ── ÉTAPE 15 : Liste "à réviser" ─────────────────────────────────────
        separator("ÉTAPE 15 — Véhicules à réviser (lambda + streams)");

        List<Vehicule> aReviser = service.vehiculesAReviser(80000, 5, 10);
        if (aReviser.isEmpty()) {
            System.out.println("  Aucun véhicule à réviser.");
        } else {
            aReviser.forEach(v -> System.out.println(
                "  → " + v.getImmatriculation() + " | " + v.getMarque()
                + " | " + v.getKilometrage() + " km | Année " + v.getAnnee()));
        }

        separator("FIN DU SCÉNARIO");
    }

    private static void separator(String titre) {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("  " + titre);
        System.out.println("═".repeat(60));
    }
}
