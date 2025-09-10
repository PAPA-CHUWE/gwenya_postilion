package com.nmbz.gwenyaplus.service;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:35 AM
 */
import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;

public interface OperationMapperService {
    NMBApiResponse process(NMBZApiRequest paramNMBZApiRequest) throws Exception;
}