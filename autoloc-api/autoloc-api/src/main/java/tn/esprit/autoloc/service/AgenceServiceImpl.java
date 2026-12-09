package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;

import java.util.List;

@Primary
@Service
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long> implements IAgenceService, IAgenceSimulationService, ISimuler {

    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository agenceRepository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(agenceRepository);
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
    }

    private IAgenceRepository getRepository() {
        return (IAgenceRepository) repository;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence existing, Agence entity) {
        existing.setNom(entity.getNom());
        existing.setVille(entity.getVille());
        existing.setAdresse(entity.getAdresse());
        existing.setTelephone(entity.getTelephone());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return Utils.isNotEmpty(agence.getNom()) && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    @ReportBehavior(type = ReportType.HYBRID)
    public String simuler(Agence agence, int nbjours, VehiculeOffre offre) {
        StringBuilder rapport = new StringBuilder();
        rapport.append("Id : ").append(agence.getIdAgence()).append("\n")
                .append("Nom : ").append(agence.getNom()).append("\n")
                .append("Telephone : ").append(agence.getTelephone()).append("\n");

        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbjours, offre);
        }

        rapport.append("Total : ").append(total).append("\n");
        return rapport.toString();
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(Long id, Agence agence) {
        // 1. mettre à jour d'abord l'agence
        var existante = update(id, agence);

        // 2. insérer les employés via le service des employés
        var nouveaux = agence.getEmployes();
        for (Employe employe : nouveaux) {
            employe.setAgence(existante);
            employeService.create(employe);
        }

        // 3. mettre à jour l'effectif avec la taille de la liste
        existante.setEffectif(nouveaux.size());
        return repository.save(existante);
    }

    @Override
    public Agence findByNom(String nom) {
        var list = getRepository().findByNom(nom);
        if (list.isEmpty()){
            throw new ResourceNotFoundException(getEntityName(), "Nom :", nom);
        }
        if (list.size() > 1){
            throw new MultipleChoicesException(getEntityName(), "Nom :", nom);
        }
        return list.get(0);
    }

    @Override
    public List<Agence> findByAdresse(String adresse) {
        return getRepository().findByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    public List<AgenceVehiculeCount> countVehiculesParAgence() {
        return ((IAgenceRepository) repository).countVehiculesParAgence();
    }

    @Override
    @ReportBehavior(type = ReportType.LOGGER)
    @Scheduled(fixedRate = 15000)
    public void checkEffectif() {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);

        reporter.putHeader("La vérification de l'effectif est en cours...");

        for (AgenceVehiculeCount a : countVehiculesParAgence()) {
            long effectif = a.effectif() == null ? 0 : a.effectif();
            if (effectif != a.nbEmployes()) {
                reporter.putEffectif("Incohérence pour l'agence " + a.nom()
                        + " (id=" + a.idAgence() + ") : effectif déclaré = " + effectif
                        + ", employés réels = " + a.nbEmployes());
            }
        }
    }

}