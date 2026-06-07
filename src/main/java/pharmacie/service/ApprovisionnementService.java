package pharmacie.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pharmacie.dao.MedicamentRepository;
import pharmacie.entity.Fournisseur;
import pharmacie.entity.Medicament;

import java.util.*;

@Service
public class ApprovisionnementService {

    private final MedicamentRepository medicamentRepository;

    public ApprovisionnementService(MedicamentRepository medicamentRepository) {
        this.medicamentRepository = medicamentRepository;
    }

    @Transactional(readOnly = true)
    public List<String> declencherReapprovisionnement() {
        List<Medicament> aReapprovisionner = medicamentRepository.findAll().stream()
            .filter(m -> m.getUnitesEnStock() < m.getNiveauDeReappro())
            .toList();

        if (aReapprovisionner.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Fournisseur, Map<String, List<Medicament>>> mailMap = new HashMap<>();

        for (Medicament med : aReapprovisionner) {
            Set<Fournisseur> fournisseurs = med.getCategorie().getFournisseurs();
            for (Fournisseur f : fournisseurs) {
                mailMap.putIfAbsent(f, new HashMap<>());
                Map<String, List<Medicament>> catMap = mailMap.get(f);

                String libelleCat = med.getCategorie().getLibelle();
                catMap.putIfAbsent(libelleCat, new ArrayList<>());
                catMap.get(libelleCat).add(med);
            }
        }

        List<String> fournisseursContactes = new ArrayList<>();

        for (Map.Entry<Fournisseur, Map<String, List<Medicament>>> entry : mailMap.entrySet()) {
            Fournisseur f = entry.getKey();
            Map<String, List<Medicament>> categoriesMed = entry.getValue();

            StringBuilder emailBody = new StringBuilder();
            emailBody.append("Bonjour ").append(f.getNom()).append(",\n\n");
            emailBody.append("Voici la liste des médicaments ayant besoin d'un réapprovisionnement urgent. ");
            emailBody.append("Merci de nous transmettre un devis dans les plus brefs délais :\n\n");

            for (Map.Entry<String, List<Medicament>> catEntry : categoriesMed.entrySet()) {
                emailBody.append("■ Catégorie : ").append(catEntry.getKey()).append("\n");
                for (Medicament m : catEntry.getValue()) {
                    int quantiteACommander = m.getNiveauDeReappro() - m.getUnitesEnStock();
                    emailBody.append("  - ").append(m.getNom())
                        .append(" (Réf: ").append(m.getReference()).append(")")
                        .append(" | Stock actuel : ").append(m.getUnitesEnStock())
                        .append(" | Quantité suggérée : ").append(quantiteACommander).append("\n");
                }
                emailBody.append("\n");
            }

            emailBody.append("Cordialement,\nLa Pharmacie Centrale.");

            envoyerEmail(f.getEmail(), "Demande de devis de réapprovisionnement", emailBody.toString());
            fournisseursContactes.add(f.getNom() + " (" + f.getEmail() + ")");
        }

        return fournisseursContactes;
    }

    private void envoyerEmail(String to, String subject, String body) {
        System.out.println("==================================================");
        System.out.println("SIMULATION ENVOI EMAIL VERS : " + to);
        System.out.println("SUJET : " + subject);
        System.out.println("--------------------------------------------------");
        System.out.println(body);
        System.out.println("==================================================\n");
    }
}
