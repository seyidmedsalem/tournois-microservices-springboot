package com.seyid.microapp.matchs.service;

import com.seyid.microapp.matchs.feign.EquipeFeignClient;
import com.seyid.microapp.matchs.feign.TournoiFeignClient;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.function.Supplier;

/** Accès aux équipes et tournois gérés par les autres microservices. */
@Service
public class ReferenceService {
    private static final Logger log = LoggerFactory.getLogger(ReferenceService.class);

    private final EquipeFeignClient equipeClient;
    private final TournoiFeignClient tournoiClient;

    public ReferenceService(EquipeFeignClient equipeClient, TournoiFeignClient tournoiClient) {
        this.equipeClient = equipeClient;
        this.tournoiClient = tournoiClient;
    }

    /** 400 si une référence n'existe pas, 503 si le service concerné est injoignable. */
    public void verifier(Long idTournois, Collection<Long> idEquipes) {
        exiger(() -> tournoiClient.getTournoiById(idTournois), "Tournoi", idTournois);
        for (Long id : idEquipes) exiger(() -> equipeClient.getEquipeById(id), "Équipe", id);
    }

    /** Lecture tolérante aux pannes : null si la donnée n'est pas disponible. */
    public <T> T lire(Supplier<T> appel) {
        try {
            return appel.get();
        } catch (Exception ex) {
            log.warn("Appel distant en échec : {}", ex.getMessage());
            return null;
        }
    }

    private void exiger(Supplier<?> appel, String type, Long id) {
        try {
            appel.get();
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, type + " inexistant(e) : " + id);
        } catch (Exception ex) {
            log.warn("Vérification impossible ({} {}) : {}", type, id, ex.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Vérification impossible, service distant injoignable (" + type + ")");
        }
    }
}
