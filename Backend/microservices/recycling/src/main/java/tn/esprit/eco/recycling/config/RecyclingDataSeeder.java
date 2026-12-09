package tn.esprit.eco.recycling.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.esprit.eco.recycling.entity.MaterialType;
import tn.esprit.eco.recycling.entity.RecyclingCenter;
import tn.esprit.eco.recycling.repository.RecyclingCenterRepository;

import java.util.List;
import java.util.Set;

@Component
public class RecyclingDataSeeder implements CommandLineRunner {

    private final RecyclingCenterRepository centerRepository;

    public RecyclingDataSeeder(RecyclingCenterRepository centerRepository) {
        this.centerRepository = centerRepository;
    }

    @Override
    public void run(String... args) {
        if (centerRepository.count() > 0) {
            return;
        }
        centerRepository.saveAll(List.of(
                build("Tunis Green Sorting Hub", "Rue de l'Environnement, Charguia 1", "Tunis",
                        36.8392, 10.2064, Set.of(MaterialType.PLASTIC, MaterialType.PAPER, MaterialType.GLASS, MaterialType.METAL), 8000.0, "+216 71 200 101"),
                build("La Marsa Eco Drop-Off", "Avenue Habib Bourguiba, La Marsa", "La Marsa",
                        36.8782, 10.3247, Set.of(MaterialType.PLASTIC, MaterialType.GLASS, MaterialType.PAPER), 4000.0, "+216 71 200 202"),
                build("Ariana E-Waste & Metal Center", "Zone Industrielle Chotrana", "Ariana",
                        36.8665, 10.1647, Set.of(MaterialType.ELECTRONICS, MaterialType.METAL, MaterialType.PLASTIC), 6500.0, "+216 71 200 303"),
                build("Lac Compost & Organics Station", "Les Berges du Lac 2", "Tunis",
                        36.8444, 10.2672, Set.of(MaterialType.ORGANIC, MaterialType.PAPER), 5000.0, "+216 71 200 404")
        ));
    }

    private RecyclingCenter build(String name, String address, String city, double lat, double lon,
                                  Set<MaterialType> materials, double capacityKg, String phone) {
        RecyclingCenter c = new RecyclingCenter();
        c.setName(name);
        c.setAddress(address);
        c.setCity(city);
        c.setLatitude(lat);
        c.setLongitude(lon);
        c.setAcceptedMaterials(materials);
        c.setCapacityKg(capacityKg);
        c.setActive(true);
        c.setPhone(phone);
        return c;
    }
}
