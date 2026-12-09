package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;

import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long>  {
    boolean hasVehicules(Long id);
    String simuler(Agence agence, int nbjours, VehiculeOffre offre);
    Agence ajouterEmployes(Long id, Agence agence);
    Agence findByNom(String nom);
    List<Agence> findByAdresse(String adresse);
    List<AgenceVehiculeCount> countVehiculesParAgence();
    void checkEffectif();
}