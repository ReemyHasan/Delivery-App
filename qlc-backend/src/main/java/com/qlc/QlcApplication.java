package com.qlc;

import io.jsonwebtoken.security.Keys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import java.security.Key;
import java.util.Base64;

@EnableAsync
@SpringBootApplication
public class QlcApplication {

//	public static String generateSecretKey() {
//		Key key = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256);
//		return Base64.getEncoder().encodeToString(key.getEncoded());
//	}
	public static void main(String[] args) {
//		String secretKey = generateSecretKey();
//		System.out.println("Generated JWT Secret Key (JJWT): " + secretKey);
		SpringApplication.run(QlcApplication.class, args);
	}

}
