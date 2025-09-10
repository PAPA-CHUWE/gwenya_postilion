package com.nmbz.gwenyaplus.TerminalManagement;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TerminalManagement {

    @Id
    @GeneratedValue
    private Long id;

    private String terminalId; // POS Number
    private String transactionId;
    private String merchantId;
    private double transactionAmount;
    private Date transactionTimestamp;
    private boolean transactionStatus; // True for success, false for failure
    private String responseCode;
    private String authorizationCode;
    private String customerInfo;
    private String transactionType;
    private String errorMessage;




}
