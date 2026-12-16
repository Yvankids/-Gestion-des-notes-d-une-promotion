/**
 * Porte l'identité d'un apprenant (matricule et nom, immuables) et ses notes.
 * Les notes sont rangées dans un tableau parallèle au tableau des évaluations :
 * la note d'indice i correspond à l'évaluation d'indice i. Une note non saisie vaut -1.
 */
public class Apprenant {

    /** Valeur représentant une note non encore saisie. */
    public static final double NOTE_ABSENTE = -1;

    /** Compteur partagé par tous les apprenants : sert à fabriquer les matricules. */
    private static int compteur = 0;

    private final String matricule;
    private final String nom;
    private final double[] notes;

    /**
     * Crée un apprenant et lui attribue automatiquement un matricule (TGB26-001, TGB26-002…).
     * Le compteur n'avance que si la création réussit.
     *
     * @param nom           nom complet (non vide)
     * @param nbEvaluations nombre d'évaluations de la promotion
     * @throws IllegalArgumentException si le nom est vide ou si le nombre d'évaluations est invalide
     */
    public Apprenant(String nom, int nbEvaluations) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        }
        if (nbEvaluations <= 0) {
            throw new IllegalArgumentException("Il faut au moins une évaluation.");
        }
        compteur++;
        this.matricule = String.format("TGB26-%03d", compteur);
        this.nom = nom.trim();
        this.notes = new double[nbEvaluations];
        for (int i = 0; i < notes.length; i++) {
            notes[i] = NOTE_ABSENTE;
        }
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    /** @return vrai si la valeur est une note correcte (entre 0 et 20 inclus) */
    public static boolean noteValide(double note) {
        return note >= 0 && note <= 20; // faux aussi pour NaN
    }

    /**
     * Enregistre la note d'une évaluation, après validation.
     *
     * @param indice indice de l'évaluation
     * @param note   note entre 0 et 20
     * @throws IllegalArgumentException si l'indice ou la note est invalide
     */
    public void setNote(int indice, double note) {
        if (indice < 0 || indice >= notes.length) {
            throw new IllegalArgumentException("Évaluation inconnue.");
        }
        if (!noteValide(note)) {
            throw new IllegalArgumentException("Note invalide : elle doit être comprise entre 0 et 20.");
        }
        notes[indice] = note;
    }

    /** @return la note de l'évaluation d'indice donné, ou -1 si elle n'est pas saisie */
    public double getNote(int indice) {
        return notes[indice];
    }

    /** @return vrai si la note de l'évaluation d'indice donné a été saisie */
    public boolean noteSaisie(int indice) {
        return notes[indice] >= 0;
    }

    /**
     * Calcule la moyenne pondérée sur les seules notes saisies :
     * somme(note × coefficient) / somme des coefficients des notes saisies.
     *
     * @param evaluations les évaluations de la promotion (même ordre que les notes)
     * @return la moyenne, ou -1 si aucune note n'est saisie
     */
    public double moyenne(Evaluation[] evaluations) {
        double somme = 0;
        int sommeCoefficients = 0;
        for (int i = 0; i < notes.length && i < evaluations.length; i++) {
            if (notes[i] >= 0) {
                somme += notes[i] * evaluations[i].getCoefficient();
                sommeCoefficients += evaluations[i].getCoefficient();
            }
        }
        if (sommeCoefficients == 0) {
            return NOTE_ABSENTE;
        }
        return somme / sommeCoefficients;
    }

    /**
     * @param moyenne une moyenne sur 20
     * @return la mention correspondante
     */
    public static String mention(double moyenne) {
        if (moyenne >= 16) {
            return "Très bien";
        } else if (moyenne >= 14) {
            return "Bien";
        } else if (moyenne >= 12) {
            return "Assez bien";
        } else if (moyenne >= 10) {
            return "Passable";
        }
        return "Ajourné";
    }
}
