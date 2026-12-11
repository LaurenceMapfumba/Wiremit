package com.wiremit.transfers;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "recipients")
public class Recipient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerUsername;
    private String displayName;
    private String destinationRef;

    protected Recipient() {
    }

    public Recipient(String customerUsername, String displayName, String destinationRef) {
        this.customerUsername = customerUsername;
        this.displayName = displayName;
        this.destinationRef = destinationRef;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDestinationRef() {
        return destinationRef;
    }
}
