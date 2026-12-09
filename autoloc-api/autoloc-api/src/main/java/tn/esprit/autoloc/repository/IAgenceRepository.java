package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findByNom(String nom );
    List<Agence> findByAdresseContainingIgnoreCase(String adresse);
    @Query("""
    SELECT new tn.esprit.autoloc.repository.dto.AgenceVehiculeCount(
        a.idAgence, a.nom, COUNT(DISTINCT v), a.effectif, COUNT(DISTINCT e))
    FROM Agence a
    LEFT JOIN a.vehicules v
    LEFT JOIN a.employes e
    GROUP BY a.idAgence, a.nom, a.effectif
    """)
    List<AgenceVehiculeCount> countVehiculesParAgence();
}