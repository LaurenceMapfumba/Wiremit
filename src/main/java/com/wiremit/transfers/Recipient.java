package com.wiremit.transfers;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "recipients")
public class Recipient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "display_name", nullable = false, length = 150)

    private String displayName;

    @Column(name = "destination_ref", nullable = false, length = 100)
    private String destinationRef;

    protected Recipient() {
    }

    public Recipient(Customer customer, String displayName, String destinationRef) {
        this.customer = customer;
        this.displayName = displayName;
        this.destinationRef = destinationRef;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDestinationRef() {
        return destinationRef;
    }
}
