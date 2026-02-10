
package com.seyid.microapp.matchs.feign;

import com.seyid.microapp.matchs.dto.EquipeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "equipe-service", path = "/equipes")
public interface EquipeFeignClient {
    @GetMapping("/{id}")
    EquipeDTO getEquipeById(@PathVariable("id") Long id);
}
