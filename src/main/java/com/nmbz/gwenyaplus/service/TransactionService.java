package com.nmbz.gwenyaplus.service;


import com.nmbz.gwenyaplus.model.Transaction;
import com.nmbz.gwenyaplus.requests.SalesReturnsRequest;
import com.nmbz.gwenyaplus.requests.transactionrequests.TransactionRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;

public interface TransactionService {
  Transaction createTransaction(TransactionRequest transactionRequest);
}
