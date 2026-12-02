package esprit.canditature.dto;

import esprit.canditature.entity.Application;

public record ApplicationDetails(Application application, Candidate candidate, JobDto job) {}
