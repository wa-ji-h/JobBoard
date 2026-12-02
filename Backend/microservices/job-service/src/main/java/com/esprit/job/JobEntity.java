package com.esprit.job;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "jobs")
public class JobEntity {

    @Id
    private Long id;
    private String name;
    private String description;
    private boolean available;
    private LocalDate date;

    protected JobEntity() {
    }

    public JobEntity(Long id, String name, String description, boolean available, LocalDate date) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.available = available;
        this.date = date;
    }

    public JobDto toDto() {
        return new JobDto(id, name, description, available, date);
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
