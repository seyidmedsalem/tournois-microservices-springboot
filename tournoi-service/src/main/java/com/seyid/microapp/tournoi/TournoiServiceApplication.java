
package com.seyid.microapp.tournoi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class TournoiServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TournoiServiceApplication.class, args);
    }
}
