package com.esprit.candidat;

import jakarta.persistence.Embeddable;

@Embeddable
public class CandidateAddress {

    private Long id;
    private String street;
    private String houseNumber;
    private String zipCode;
    private Long candidateId;

    protected CandidateAddress() {
    }

    public CandidateAddress(Long id, String street, String houseNumber, String zipCode, Long candidateId) {
        this.id = id;
        this.street = street;
        this.houseNumber = houseNumber;
        this.zipCode = zipCode;
        this.candidateId = candidateId;
    }

    public AddressDto toDto() {
        return new AddressDto(id, street, houseNumber, zipCode, candidateId);
    }
}
