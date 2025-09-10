package com.nmbz.gwenyaplus.pojo;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:34 AM
 */
import com.nmbz.gwenyaplus.requests.transactionrequests.TransactionRequest;
import io.swagger.annotations.ApiModelProperty;
import java.util.HashMap;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
public class NMBZApiRequest<T> {
    @ApiModelProperty(notes = "Specifies the operation to be performed")
    private String operation;
    private String accessToken;
    private String uuid;
    private String deviceId;
    private Boolean asyncRequest;
    @ApiModelProperty(notes = "Channel making the request")
    private String channel;
    @ApiModelProperty(notes = "values per specific operation.These vary depending on operation")
    private Map<Object, Object> requestBody = new HashMap<>();
    private Boolean async;
    TransactionRequest transactionRequest;
    public String toString() {
        return "NMBZApiRequestData{operation='" + this.operation + '\'' + ", accessToken='" + this.accessToken + '\'' + ", uuid='" + this.uuid + '\'' + ", asyncRequest=" + this.asyncRequest + ", channel='" + this.channel + '\'' + ", requestBody=" + this.requestBody + ", async=" + this.async + '}';
    }
}

