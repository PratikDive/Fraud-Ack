package com.I4C.Entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.UniqueConstraint;


@Entity
@Table(
    name = "incident_details_1",
    uniqueConstraints = @UniqueConstraint(columnNames = {"rrn", "amount"})
)
@Data
public class IncidentDetails implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "incident_seq")
    @SequenceGenerator(name = "incident_seq", sequenceName = "INCIDENT_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "rrn", length = 20, nullable = false)
    private String rrn;

    @Column(name = "amount", columnDefinition = "NUMBER(12,2)", nullable = false)
    private double amount;

    @Column(name = "first6digit", length = 10)
    private String first6digit;

    @Column(name = "last4digit", length = 10)
    private String last4digit;

    @Column(name = "cardlength")
    private int cardlength;

    @Column(name = "transaction_date", length = 10)
    private String transactionDate;

    @Column(name = "transaction_time", length = 5)
    private String transactionTime;

    @Column(name = "disputed_amount", columnDefinition = "NUMBER(12,2)")
    private double disputedAmount;

    @Column(name = "layer")
    private int layer;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "ack_id",
        referencedColumnName = "id",
        nullable = false
    )
    private AcknowledgmentCoreDetails acknowledgment;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters and setters

  
}