import java.util.Scanner;

/**
 * Dialogue avec l'utilisateur : menu console, saisies validées et appels à {@link Promotion}.
 * Aucune logique de calcul ici.
 */
public class 1GestionNotes {

    /** Un seul Scanner pour toute l'application. Toutes les lectures se font avec nextLine(). */
    private static final Scanner SCANNER = new Scanner(System.in);

    private static Promotion promotion;

    public static void main(String[] args) {
        promotion = new Promotion(new Evaluation[]{
                new Evaluation("TP", 1),
                new Evaluation("Jalon", 2),
                new Evaluation("Projet", 3)
        });

        int choix;
        do {
            afficherMenu();
            choix = lireEntier("Votre choix : ", 0, 6);
            switch (choix) {
                case 1 -> ajouter();
                case 2 -> saisir();
                case 3 -> releve();
                case 4 -> classement();
                case 5 -> statistiques();
                case 6 -> rechercher();
                default -> { /* 0 : quitter */ }
            }
        } while (choix != 0);
        System.out.println("Au revoir.");
    }

    private static void afficherMenu() {
        System.out.println();
        System.out.println("=== Gestion des notes de la promotion ===");
        System.out.println("1. Ajouter un apprenant");
        System.out.println("2. Saisir les notes d'une évaluation");
        System.out.println("3. Afficher le relevé");
        System.out.println("4. Afficher le classement");
        System.out.println("5. Afficher les statistiques");
        System.out.println("6. Rechercher un apprenant (bulletin)");
        System.out.println("0. Quitter");
    }

    private static void ajouter() {
        if (promotion.estPleine()) {
            System.out.println("Ajout impossible : promotion complète (" + Promotion.CAPACITE_MAX + " apprenants).");
            return;
        }
        String nom = lireLigne("Nom de l'apprenant : ");
        try {
            String matricule = promotion.ajouter(nom);
            System.out.println("Apprenant ajouté : " + nom.trim() + " (" + matricule + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Ajout annulé : " + e.getMessage());
        }
    }

    private static void saisir() {
        if (promotion.getEffectif() == 0) {
            System.out.println("Aucun apprenant : ajoutez-en d'abord.");
            return;
        }
        System.out.println("Évaluations :");
        for (int j = 0; j < promotion.getNbEvaluations(); j++) {
            Evaluation e = promotion.getEvaluation(j);
            System.out.println("  " + (j + 1) + ". " + e.getLibelle() + " (coefficient " + e.getCoefficient() + ")");
        }
        int evaluation = lireEntier("Évaluation à saisir : ", 1, promotion.getNbEvaluations()) - 1;
        for (int i = 0; i < promotion.getEffectif(); i++) {
            double note = lireNote("Note de " + promotion.nomApprenant(i) + " : ");
            promotion.saisirNote(i, evaluation, note);
        }
        System.out.println("Notes enregistrées.");
    }

    private static void releve() {
        if (promotion.getEffectif() == 0) {
            System.out.println("Aucun apprenant inscrit.");
            return;
        }
        promotion.afficherReleve();
    }

    private static void classement() {
        if (promotion.getEffectif() == 0) {
            System.out.println("Aucun apprenant inscrit.");
            return;
        }
        promotion.classement();
    }

    private static void statistiques() {
        promotion.afficherStatistiques();
    }

    private static void rechercher() {
        String matricule = lireLigne("Matricule : ");
        int indice = promotion.chercher(matricule);
        if (indice < 0) {
            System.out.println("Aucun apprenant avec ce matricule.");
        } else {
            promotion.afficherBulletin(indice);
        }
    }

    // ----------------------------------------------------------------- saisies

    /**
     * Lit une ligne. Si l'entrée est fermée (fin de fichier), le programme se termine proprement
     * au lieu de planter.
     */
    private static String lireLigne(String invite) {
        System.out.print(invite);
        if (!SCANNER.hasNextLine()) {
            System.out.println();
            System.out.println("Fin de la saisie. Au revoir.");
            System.exit(0);
        }
        return SCANNER.nextLine();
    }

    /** Lit un entier entre min et max, en reposant la question tant que la saisie est invalide. */
    private static int lireEntier(String invite, int min, int max) {
        while (true) {
            String texte = lireLigne(invite).trim();
            if (texte.matches("\\d{1,9}")) {
                int valeur = Integer.parseInt(texte);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
            }
            System.out.println("Saisie invalide.");
        }
    }

    /** Lit une note entre 0 et 20 (virgule ou point décimal), en reposant la question si besoin. */
    private static double lireNote(String invite) {
        while (true) {
            String texte = lireLigne(invite).trim().replace(',', '.');
            if (texte.matches("\\d+(\\.\\d+)?")) {
                double valeur = Double.parseDouble(texte);
                if (Apprenant.noteValide(valeur)) {
                    return valeur;
                }
            }
            System.out.println("Note invalide : entrez un nombre entre 0 et 20.");
        }
    }
}
