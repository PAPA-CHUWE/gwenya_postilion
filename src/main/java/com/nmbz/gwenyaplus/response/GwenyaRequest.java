package com.nmbz.gwenyaplus.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class GwenyaRequest<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = -3668890959086309518L;

    private String channel;
    private String deviceId;
    private double longitude;
    private double latitude;
    private Map<String, T> requestBody = new HashMap<>();
    public GwenyaRequest(String channel, String deviceId, double longitude, double latitude) {
        this.channel = channel;
        this.deviceId = deviceId;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public void put(String key, T value) {
        requestBody.put(key, value);
    }

    @Override
    public String toString() {
        return "GwenyaRequest [channel=" + channel + ", deviceId=" + deviceId + ", longitude=" + longitude + ", latitude=" + latitude + ", requestBody=" + requestBody + "]";
    }
}
