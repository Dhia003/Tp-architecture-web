package esprit.canditature.controller;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.service.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints disponibles a /mic3/candidature (sujet du prof) et a /mic3/candidature/applications (enonce de l'atelier).
 */
@RestController
@RequestMapping("/mic3/candidature")
public class ApplicationController {

    private final ApplicationService service;
    private final CandidatClient candidatClient;

    public ApplicationController(ApplicationService service, CandidatClient candidatClient) {
        this.service = service;
        this.candidatClient = candidatClient;
    }

    // Demonstration guidee
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") long id) {
        return candidatClient.findById(id);
    }

    @GetMapping({"", "/applications"})
    public List<Application> list(@RequestParam(required = false) Long candidateId,
                                  @RequestParam(required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    @GetMapping({"/{id:\\d+}", "/applications/{id}"})
    public CandidatureResponse one(@PathVariable Long id) {
        return service.findDetails(id);
    }

    @PostMapping({"", "/applications"})
    public ResponseEntity<CandidatureResponse> create(@RequestBody CandidatureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping({"/{id:\\d+}", "/applications/{id}"})
    public Application update(@PathVariable Long id, @RequestBody CandidatureRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping({"/{id:\\d+}", "/applications/{id}"})
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
