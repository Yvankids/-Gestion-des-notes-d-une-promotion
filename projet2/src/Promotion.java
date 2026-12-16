import java.util.Locale;

/**
 * Gère l'ensemble des apprenants d'une promotion et produit relevés,
 * classement et statistiques. Les tableaux internes ne sont jamais exposés.
 */
public class Promotion {

    /** Nombre maximal d'apprenants. */
    public static final int CAPACITE_MAX = 30;

    private static final String[] MENTIONS = {"Très bien", "Bien", "Assez bien", "Passable", "Ajourné"};

    private final Evaluation[] evaluations;
    private final Apprenant[] apprenants = new Apprenant[CAPACITE_MAX];
    private int effectif = 0;

    /**
     * @param evaluations les évaluations fixées au démarrage (copiées par sécurité)
     */
    public Promotion(Evaluation[] evaluations) {
        this.evaluations = evaluations.clone();
    }

    public int getEffectif() {
        return effectif;
    }

    public int getNbEvaluations() {
        return evaluations.length;
    }

    /** @return l'évaluation d'indice donné (objet non modifiable) */
    public Evaluation getEvaluation(int indice) {
        return evaluations[indice];
    }

    public boolean estPleine() {
        return effectif >= CAPACITE_MAX;
    }

    /** @return le nom de l'apprenant d'indice donné (ordre d'inscription) */
    public String nomApprenant(int indice) {
        return apprenants[indice].getNom();
    }

    /**
     * Inscrit un apprenant.
     *
     * @param nom nom complet (non vide)
     * @return le matricule attribué
     * @throws IllegalArgumentException si le nom est vide
     * @throws IllegalStateException    si la promotion est complète
     */
    public String ajouter(String nom) {
        if (estPleine()) {
            throw new IllegalStateException("Promotion complète (" + CAPACITE_MAX + " apprenants maximum).");
        }
        Apprenant nouveau = new Apprenant(nom, evaluations.length); // lève l'exception si nom vide
        apprenants[effectif] = nouveau;
        effectif++;
        return nouveau.getMatricule();
    }

    /**
     * @param matricule matricule recherché (casse ignorée)
     * @return l'indice de l'apprenant dans l'ordre d'inscription, ou -1 s'il n'existe pas
     */
    public int chercher(String matricule) {
        for (int i = 0; i < effectif; i++) {
            if (apprenants[i].getMatricule().equalsIgnoreCase(matricule.trim())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Enregistre une note pour un apprenant.
     *
     * @throws IllegalArgumentException si la note ou un indice est invalide
     */
    public void saisirNote(int indiceApprenant, int indiceEvaluation, double note) {
        if (indiceApprenant < 0 || indiceApprenant >= effectif) {
            throw new IllegalArgumentException("Apprenant inconnu.");
        }
        apprenants[indiceApprenant].setNote(indiceEvaluation, note);
    }

    /** Affiche le relevé : matricule, nom, note de chaque évaluation et moyenne pondérée. */
    public void afficherReleve() {
        StringBuilder entete = new StringBuilder(
                String.format("%-10s %-20s", "Matricule", "Nom"));
        for (Evaluation e : evaluations) {
            entete.append(String.format(" %8s", e.getLibelle()));
        }
        entete.append(String.format(" %8s", "Moyenne"));
        System.out.println(entete);
        System.out.println("-".repeat(entete.length()));

        for (int i = 0; i < effectif; i++) {
            Apprenant a = apprenants[i];
            StringBuilder ligne = new StringBuilder(
                    String.format("%-10s %-20s", a.getMatricule(), a.getNom()));
            for (int j = 0; j < evaluations.length; j++) {
                ligne.append(String.format(" %8s", a.noteSaisie(j) ? formater(a.getNote(j)) : "-"));
            }
            double moy = a.moyenne(evaluations);
            ligne.append(String.format(" %8s", moy >= 0 ? formater(moy) : "-"));
            System.out.println(ligne);
        }
    }

    /** Affiche le bulletin détaillé d'un apprenant. */
    public void afficherBulletin(int indice) {
        Apprenant a = apprenants[indice];
        System.out.println("Bulletin de " + a.getNom() + " (" + a.getMatricule() + ")");
        for (int j = 0; j < evaluations.length; j++) {
            System.out.println(String.format("  %-8s (coef %d) : %s",
                    evaluations[j].getLibelle(), evaluations[j].getCoefficient(),
                    a.noteSaisie(j) ? formater(a.getNote(j)) : "-"));
        }
        double moy = a.moyenne(evaluations);
        if (moy >= 0) {
            System.out.println("  Moyenne pondérée : " + formater(moy) + " — " + Apprenant.mention(moy));
        } else {
            System.out.println("  Moyenne pondérée : - (aucune note saisie)");
        }
    }

    /**
     * Affiche le classement par moyenne décroissante, avec rang et mention.
     * Le tri par sélection porte sur un tableau d'indices : l'ordre d'inscription
     * n'est pas modifié. En cas d'égalité, l'apprenant inscrit en premier passe devant.
     */
    public void classement() {
        double[] moyennes = calculerMoyennes();
        int[] ordre = ordreDecroissant(moyennes);

        System.out.println(String.format("%-5s %-10s %-20s %8s  %s",
                "Rang", "Matricule", "Nom", "Moyenne", "Mention"));
        for (int r = 0; r < ordre.length; r++) {
            int i = ordre[r];
            boolean aMoyenne = moyennes[i] >= 0;
            System.out.println(String.format("%-5d %-10s %-20s %8s  %s",
                    r + 1, apprenants[i].getMatricule(), apprenants[i].getNom(),
                    aMoyenne ? formater(moyennes[i]) : "-",
                    aMoyenne ? Apprenant.mention(moyennes[i]) : "-"));
        }
    }

    /**
     * Affiche effectif, moyenne générale, meilleure et plus faible moyenne,
     * taux de réussite (moyenne ≥ 10) et répartition par mention.
     * Seuls les apprenants ayant au moins une note sont comptés dans les moyennes.
     */
    public void afficherStatistiques() {
        double[] moyennes = calculerMoyennes();
        int avecMoyenne = 0;
        int reussites = 0;
        double somme = 0;
        double meilleure = 0;
        double plusFaible = 20;
        int[] parMention = new int[MENTIONS.length];

        for (int i = 0; i < effectif; i++) {
            if (moyennes[i] < 0) {
                continue;
            }
            avecMoyenne++;
            somme += moyennes[i];
            if (moyennes[i] > meilleure) {
                meilleure = moyennes[i];
            }
            if (moyennes[i] < plusFaible) {
                plusFaible = moyennes[i];
            }
            if (moyennes[i] >= 10) {
                reussites++;
            }
            String mention = Apprenant.mention(moyennes[i]);
            for (int m = 0; m < MENTIONS.length; m++) {
                if (MENTIONS[m].equals(mention)) {
                    parMention[m]++;
                }
            }
        }

        System.out.println("Effectif              : " + effectif);
        if (avecMoyenne == 0) {
            System.out.println("Aucune note saisie : pas de statistiques de moyennes.");
            return;
        }
        System.out.println("Moyenne générale      : " + formater(somme / avecMoyenne));
        System.out.println("Meilleure moyenne     : " + formater(meilleure));
        System.out.println("Plus faible moyenne   : " + formater(plusFaible));
        System.out.println("Taux de réussite      : "
                + String.format(Locale.FRANCE, "%.1f %%", 100.0 * reussites / avecMoyenne));
        System.out.println("Répartition par mention :");
        for (int m = 0; m < MENTIONS.length; m++) {
            System.out.println(String.format("  %-11s %s %d", MENTIONS[m], "#".repeat(parMention[m]), parMention[m]));
        }
    }

    /** @return les moyennes de tous les apprenants, dans l'ordre d'inscription (-1 si aucune note) */
    private double[] calculerMoyennes() {
        double[] moyennes = new double[effectif];
        for (int i = 0; i < effectif; i++) {
            moyennes[i] = apprenants[i].moyenne(evaluations);
        }
        return moyennes;
    }

    /** Tri par sélection d'un tableau d'indices selon les moyennes décroissantes. */
    private int[] ordreDecroissant(double[] moyennes) {
        int[] ordre = new int[effectif];
        for (int i = 0; i < effectif; i++) {
            ordre[i] = i;
        }
        for (int i = 0; i < ordre.length - 1; i++) {
            int meilleur = i;
            for (int j = i + 1; j < ordre.length; j++) {
                double mj = moyennes[ordre[j]];
                double mm = moyennes[ordre[meilleur]];
                if (mj > mm || (mj == mm && ordre[j] < ordre[meilleur])) {
                    meilleur = j;
                }
            }
            int temp = ordre[i];
            ordre[i] = ordre[meilleur];
            ordre[meilleur] = temp;
        }
        return ordre;
    }

    /** Arrondit à deux décimales, avec la virgule française. */
    private static String formater(double valeur) {
        return String.format(Locale.FRANCE, "%.2f", valeur);
    }
}
