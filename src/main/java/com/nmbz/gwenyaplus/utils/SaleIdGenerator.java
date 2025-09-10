package com.nmbz.gwenyaplus.utils;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Configuration
public class SaleIdGenerator {

    @Bean
    public static String generateSaleId() {
        UUID uuid = UUID.randomUUID();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyMMdd");
        String currentDate = dateFormat.format(new Date());
        String saleId = currentDate + uuid.toString().replace("-", "").substring(0, 7);
        return "SO" + saleId;
    }

}
