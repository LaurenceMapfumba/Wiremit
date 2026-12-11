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
import jakarta.persistence.Convert;

@Entity
@Table(name = "recipients")
public class Recipient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "display_name", nullable = false, columnDefinition = "TEXT")
    private String displayName;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "destination_ref", nullable = false, columnDefinition = "TEXT")
    private String destinationRef;

    @Column(name = "destination_ref_hash", nullable = false, length = 64)
    private String destinationRefHash;

    protected Recipient() {
    }

    public Recipient(Customer customer, String displayName, String destinationRef) {
        this(customer, displayName, destinationRef, null);
    }

    public Recipient(
            Customer customer, String displayName, String destinationRef, String destinationRefHash) {
        this.customer = customer;
        this.displayName = displayName;
        this.destinationRef = destinationRef;
        this.destinationRefHash = destinationRefHash;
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
