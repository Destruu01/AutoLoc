package tn.esprit.autoloc.calcul;

public enum VehiculeOffre {
    STANDARD("Standard"),
    WEEKEND("Weekend"),
    LONGUE_DUREE("Longue durée");

    private final String nomStrategie;

    VehiculeOffre(String nomStrategie) {
        this.nomStrategie = nomStrategie;
    }

    public String getNomStrategie() {
        return nomStrategie;
    }
}
