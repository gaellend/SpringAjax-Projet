package pharmacie.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pharmacie.dao.CategorieRepository;
import pharmacie.dao.FournisseurRepository;
import pharmacie.entity.Categorie;
import pharmacie.entity.Fournisseur;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initFournisseurs(CategorieRepository catRepo, FournisseurRepository fouRepo) {
        return args -> {
            if (fouRepo.count() == 0) {
                Fournisseur f1 = new Fournisseur(null, "Fournisseur Alpha", "pharmacie.central+f1@gmail.com", new HashSet<>());
                Fournisseur f2 = new Fournisseur(null, "Fournisseur Beta", "pharmacie.central+f2@gmail.com", new HashSet<>());
                Fournisseur f3 = new Fournisseur(null, "Fournisseur Gamma", "pharmacie.central+f3@gmail.com", new HashSet<>());

                fouRepo.saveAll(List.of(f1, f2, f3));

                List<Categorie> categories = catRepo.findAll();
                for (Categorie cat : categories) {
                    cat.getFournisseurs().addAll(Set.of(f1, f2));
                    f1.getCategories().add(cat);
                    f2.getCategories().add(cat);
                    catRepo.save(cat);
                }
            }
        };
    }
}
