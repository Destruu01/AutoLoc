package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.ErrorResponse;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratMapper;

import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats")
public class ContratController {
    private final IContratService contratService;
    private final ContratMapper contratMapper;

    @Operation(summary = "Lister les contrats",
            description = "Retourne la liste complète des contrats")
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping
    public List<ContratDTO> findAll() {
        return contratMapper.toDTOList(contratService.findAll());
    }

    @Operation(summary = "Consulter un contrat",
            description = "Retourne le contrat correspondant à l'identifiant")
    @ApiResponse(responseCode = "200", description = "Contrat trouvé")
    @ApiResponse(responseCode = "404", description = "Contrat inexistant",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ContratDTO findById(
            @Parameter(description = "Identifiant du contrat", example = "1")
            @PathVariable Long id) {
        return contratMapper.toDTO(contratService.findById(id));
    }

    @Operation(summary = "Ajouter un contrat",
            description = "L'identifiant est généré automatiquement et ne doit pas être fourni")
    @ApiResponse(responseCode = "201", description = "Contrat créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant fourni",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO create(@Valid @RequestBody ContratDTO contratDTO) {
        Contrat contrat = contratMapper.fromDTO(contratDTO);
        return contratMapper.toDTO(contratService.create(contrat));
    }

    @Operation(summary = "Modifier un contrat",
            description = "Met à jour le contrat correspondant à l'identifiant")
    @ApiResponse(responseCode = "200", description = "Contrat modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Contrat inexistant",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ContratDTO update(
            @Parameter(description = "Identifiant du contrat", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ContratDTO contratDTO) {
        Contrat contrat = contratMapper.fromDTO(contratDTO);
        return contratMapper.toDTO(contratService.update(id, contrat));
    }

    @Operation(summary = "Supprimer un contrat",
            description = "Supprime le contrat correspondant à l'identifiant")
    @ApiResponse(responseCode = "204", description = "Contrat supprimé")
    @ApiResponse(responseCode = "404", description = "Contrat inexistant",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant du contrat", example = "1")
            @PathVariable Long id) {
        contratService.deleteById(id);
    }

    // Q17
    @Operation(summary = "Contrats signés dans l'année en cours")
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping("/annee-courante")
    public List<ContratDTO> findSignedThisYear() {
        return contratMapper.toDTOList(contratService.findSignedThisYear());
    }
}