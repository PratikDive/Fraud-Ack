package com.I4C.Entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;



import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;


@Entity
@Table(name = "ACK_CORE_DETAILS_1")
@Data
public class AcknowledgmentCoreDetails implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ack_core_details_seq")
    @SequenceGenerator(
        name = "ack_core_details_seq",
        sequenceName = "ACK_CORE_DETAILS_SEQ", // must match your Oracle sequence name
        allocationSize = 1                     // important: matches INCREMENT BY 1
    )
    private Long id;

    @Column(name = "ACKNOWLEDGEMENT_NO", nullable = false, length = 20)
    private String acknowledgementNo;

    @Column(name = "SUB_CATEGORY", nullable = false, length = 100)
    private String subCategory;

    @Column(name = "REQUESTOR", length = 50)
    private String requestor;

    @Column(name = "MODE_OF_PAYMENT", length = 50)
    private String modeOfPayment;

    @Column(name = "PAYER_BANK", length = 100)
    private String payerBank;

    @Column(name = "PAYER_BANK_CODE")
    private Integer payerBankCode;

    @Column(name = "PAYER_MOBILE_NUMBER", length = 15)
    private String payerMobileNumber;

    @Column(name = "PAYER_ACCOUNT_NUMBER", length = 30)
    private String payerAccountNumber;

    @Column(name = "STATE", length = 50)
    private String state;

    @Column(name = "DISTRICT", length = 50)
    private String district;

    @Column(name = "TRANSACTION_TYPE", length = 50)
    private String transactionType;

    @Column(name = "TRANSACTION_AMOUNT")
    private Double transactionAmount;

    @Column(name = "TRANSACTION_DATE")
    @Temporal(TemporalType.DATE)
    private Date transactionDate;

    @Column(name = "REMARKS", length = 255)
    private String remarks;
    
    @Column(name = "created_at") 
    private LocalDateTime createdAt;
    
    @Column(name = "ERROR_RESPONSE_CODE", length = 10) 
    private String errorResponseCode; 

    @Column(name = "ERROR_MESSAGE", length = 300)
    private String errorMessage; 

    @Column(name = "RESPONSE_FLAG",nullable=false) 
    private Character responseFlag;

    
 // ✅ One-to-Many relationship with IncidentDetails
    @OneToMany(
        mappedBy = "acknowledgment",   // field name in IncidentDetails
        cascade = CascadeType.ALL,     // propagate save/update/remove
        orphanRemoval = true           // delete child if removed from list
    )
    
    private List<IncidentDetails> incidents = new ArrayList<>();
    
    @Column(name = "JOB_ID", length = 100, nullable = false, unique = true)
    private String jobId;

   
	
}