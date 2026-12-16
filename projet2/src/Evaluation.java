/**
 * Décrit une évaluation de la promotion (libellé et coefficient).
 * L'objet est non modifiable : ses attributs sont {@code final}.
 */
public class Evaluation {

    private final String libelle;
    private final int coefficient;

    public Evaluation(String libelle, int coefficient) {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé ne peut pas être vide.");
        }
        if (coefficient <= 0) {
            throw new IllegalArgumentException("Le coefficient doit être strictement positif.");
        }
        this.libelle = libelle.trim();
        this.coefficient = coefficient;
    }

    public String getLibelle() {
        return libelle;
    }

    public int getCoefficient() {
        return coefficient;
    }
}
