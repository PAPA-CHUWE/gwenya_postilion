package com.nmbz.gwenyaplus.service;


import com.nmbz.gwenyaplus.requests.DirectChargeRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;

public interface DirectChargeService {
    GwenyaResponse<?> saveDirectChargeGoods(DirectChargeRequest directChargeRequest, String uuidKey) throws Exception;
    GwenyaResponse<?> getAllDirectChargedGoods(String uuidKey);

}
