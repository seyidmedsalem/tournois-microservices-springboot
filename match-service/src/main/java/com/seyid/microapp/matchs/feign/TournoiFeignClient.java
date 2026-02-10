
package com.seyid.microapp.matchs.feign;

import com.seyid.microapp.matchs.dto.TournoiDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "tournoi-service", path = "/tournois")
public interface TournoiFeignClient {
    @GetMapping("/{id}")
    TournoiDTO getTournoiById(@PathVariable("id") Long id);
}
