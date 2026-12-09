package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;

import java.util.List;

@Service
@RequiredArgsConstructor

public class BasicAgenceServiceImpl implements IAgenceService {
    private final IAgenceRepository repository;

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return Utils.isNotEmpty(agence.getNom())&& Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    public Agence create(Agence agence) {
        if(agence.getIdAgence()!=null){
            throw new IllegalArgumentException("Identifiant non null !!!!!");
        }
        if(!check(agence,true)){
            throw new IllegalArgumentException("Certains champs sont invalides !");
        }
        return repository.save(agence);
    }

    @Override
    public Agence findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence",id.toString()));
    }

    @Override
    public List<Agence> findAll() {
        return repository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        Agence existante = findById(id);
        if (!check(agence, false))
            throw new IllegalArgumentException("Agence invalide");
        existante.setNom(agence.getNom());
        existante.setVille(agence.getVille());
        existante.setAdresse(agence.getAdresse());
        existante.setTelephone(agence.getTelephone());
        return repository.save(existante);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id))
            throw new ResourceNotFoundException("Agence", String.valueOf(id));
        repository.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    @Override
    public String simuler(Agence agence, int nbjours, VehiculeOffre offre) {
        throw new UnsupportedOperationException(
                "La simulation n'est pas supportée par l'implémentation basique");
    }

    @Override
    public Agence ajouterEmployes(Long id, Agence agence) {
        return null;
    }

    @Override
    public Agence findByNom(String nom) {
        return null;
    }

    @Override
    public List<Agence> findByAdresse(String adresse) {
        return List.of();
    }

    @Override
    public List<AgenceVehiculeCount> countVehiculesParAgence() {
        return List.of();
    }

    @Override
    public void checkEffectif() {
        // Rien à faire : ce comportement n'est pas nécessaire pour cette implémentation
    }
}