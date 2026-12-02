package esprit.canditature.dto;

import java.time.LocalDate;

// Les cles doivent correspondre au JSON renvoye par le microservice job
public record JobDto(Long id, String name, String description, boolean available, LocalDate date) {}
