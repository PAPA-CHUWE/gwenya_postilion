package com.nmbz.gwenyaplus;

import com.nmbz.gwenyaplus.trafficEncryptor.AESUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

import static com.nmbz.gwenyaplus.utils.PinBlockCalculator.calculatePinBlock;
import static com.nmbz.gwenyaplus.utils.PinBlockDecoder.decodePinBlock;
@EnableFeignClients
@SpringBootApplication
@EnableScheduling
@Slf4j
public class GwenyaplusApplication {

    public static void main(String[] args) throws Exception {
        SpringApplication.run(GwenyaplusApplication.class, args);
       System.out.println("\n\n\n\nPostilion Done Loading...\n\n\n\n");

        String encryptedValue = AESUtil.encrypt("5F2A0208265F340101820218008407A0000007790000950580000000009A032201319C01919F02060000000000009F03060000000000009F090200019F10200FA501A20102000000000000000000000F010000000000000000000000009F429F1A0207169F1E084E4D4254455354319F26089598BF8A061E31669F2701809F3303E0E0C89F34033F00019F3501219F360200079F37047B5B49B49F4103174390");
        System.out.println("ENCRYPTED VALUE: " + encryptedValue);
        String decryptedValue = AESUtil.decrypt(encryptedValue);
        System.out.println("DECRYPTED VALUE: " + decryptedValue);

    }
}