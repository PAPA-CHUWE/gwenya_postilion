package com.nmbz.gwenyaplus.service;

import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public interface EDTrafficService {
    NMBApiResponse encryptTraffic(NMBZApiRequest nmbzApiRequest) throws NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException;
    NMBApiResponse decryptTraffic(NMBZApiRequest nmbzApiRequest);
}
