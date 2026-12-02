package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.NotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repo;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repo, CandidatClient candidatClient, JobClient jobClient) {
        this.repo = repo;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public List<Application> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) return repo.findByCandidateIdAndJobId(candidateId, jobId);
        if (candidateId != null) return repo.findByCandidateId(candidateId);
        if (jobId != null) return repo.findByJobId(jobId);
        return repo.findAll();
    }

    /** Candidature enrichie avec le candidat et le job (2 appels Feign). */
    public CandidatureResponse findDetails(Long id) {
        Application app = get(id);
        Candidate candidate = candidatClient.findById(app.getCandidateId());
        JobResponse job = jobClient.findById(app.getJobId());
        return toResponse(app, candidate, job);
    }

    public CandidatureResponse create(CandidatureRequest req) {
        if (req.candidateId() == null || req.jobId() == null) {
            throw new BadRequestException("candidateId et jobId sont obligatoires");
        }
        if (req.motivation() == null || req.motivation().isBlank()) {
            throw new BadRequestException("motivation obligatoire");
        }
        Candidate candidate = candidatClient.findById(req.candidateId());   // regle 1 : 404 si absent
        JobResponse job = jobClient.findById(req.jobId());                  // regle 2 : 404 si absent
        if (!Boolean.TRUE.equals(job.available())) {                        // regle 3
            throw new ConflictException("Le job n'est pas disponible");
        }
        if (repo.existsByCandidateIdAndJobId(req.candidateId(), req.jobId())) { // regle 4
            throw new ConflictException("Ce candidat a deja postule a ce job");
        }
        LocalDate date = req.applicationDate() != null ? req.applicationDate() : LocalDate.now();
        checkNotFuture(date);                                               // regle 5

        Application app = new Application();
        app.setCandidateId(req.candidateId());
        app.setJobId(req.jobId());
        app.setMotivation(req.motivation());
        app.setApplicationDate(date);
        return toResponse(repo.save(app), candidate, job);
    }

    public Application update(Long id, CandidatureRequest req) {
        Application app = get(id);
        if (req.motivation() != null) {
            if (req.motivation().isBlank()) throw new BadRequestException("motivation obligatoire");
            app.setMotivation(req.motivation());
        }
        if (req.applicationDate() != null) {
            checkNotFuture(req.applicationDate());
            app.setApplicationDate(req.applicationDate());
        }
        return repo.save(app);
    }

    public void delete(Long id) {
        repo.delete(get(id));
    }

    private CandidatureResponse toResponse(Application a, Candidate c, JobResponse j) {
        return new CandidatureResponse(a.getId(), a.getMotivation(), a.getApplicationDate(), c, j);
    }

    private Application get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Candidature " + id + " introuvable"));
    }

    private void checkNotFuture(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new BadRequestException("applicationDate ne peut pas etre dans le futur");
        }
    }
}
