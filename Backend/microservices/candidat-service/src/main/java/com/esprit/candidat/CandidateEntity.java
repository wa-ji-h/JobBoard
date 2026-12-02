package com.esprit.candidat;

import jakarta.persistence.Embedded;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "candidates")
public class CandidateEntity {

    @Id
    private Long id;
    private String firstname;
    private String lastname;
    private String email;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "id", column = @Column(name = "address_id")),
            @AttributeOverride(name = "street", column = @Column(name = "address_street")),
            @AttributeOverride(name = "houseNumber", column = @Column(name = "address_house_number")),
            @AttributeOverride(name = "zipCode", column = @Column(name = "address_zip_code")),
            @AttributeOverride(name = "candidateId", column = @Column(name = "address_candidate_id"))
    })
    private CandidateAddress address;

    protected CandidateEntity() {
    }

    public CandidateEntity(
            Long id,
            String firstname,
            String lastname,
            String email,
            CandidateAddress address) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.address = address;
    }

    public CandidateDto toDto() {
        return new CandidateDto(id, firstname, lastname, email, address.toDto());
    }
}
