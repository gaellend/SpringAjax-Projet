package pharmacie.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pharmacie.service.ApprovisionnementService;

import java.util.List;

@RestController
@RequestMapping("/api/approvisionnement")
public class ApprovisionnementController {

    private final ApprovisionnementService approvisionnementService;

    public ApprovisionnementController(ApprovisionnementService approvisionnementService) {
        this.approvisionnementService = approvisionnementService;
    }

    @PostMapping("/declencher")
    public ResponseEntity<?> declencherReappro() {
        try {
            List<String> contactes = approvisionnementService.declencherReapprovisionnement();
            if (contactes.isEmpty()) {
                return ResponseEntity.ok("Aucun médicament ne nécessite de réapprovisionnement pour le moment.");
            }
            return ResponseEntity.ok(contactes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Erreur lors du traitement ou de l'envoi des e-mails : " + e.getMessage());
        }
    }
}
