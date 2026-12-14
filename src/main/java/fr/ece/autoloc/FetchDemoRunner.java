package fr.ece.autoloc;

import fr.ece.autoloc.domain.Contrat;
import fr.ece.autoloc.domain.ModePaiement;
import fr.ece.autoloc.domain.Paiement;
import fr.ece.autoloc.repository.ContratRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class FetchDemoRunner implements CommandLineRunner {

    private final ContratRepository contratRepository;

    public FetchDemoRunner(ContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }

    @Override
    public void run(String... args) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.now());
        contrat.setMontantTotal(new BigDecimal("500.00"));
        contrat.setValide(true);

        Paiement paiement = new Paiement();
        paiement.setMontant(new BigDecimal("100.00"));
        paiement.setDatePaiement(LocalDate.now());
        paiement.setModePaiement(ModePaiement.CARTE);

        contrat.getPaiements().add(paiement);
        paiement.setContrat(contrat);

        Contrat saved = contratRepository.save(contrat);
        System.out.println("===== STEP A: contract saved (payment saved by cascade) =====");

        System.out.println("===== STEP B: loading the contract =====");
        contratRepository.findById(saved.getIdContrat());
        System.out.println("===== STEP B finished =====");

        contratRepository.deleteById(saved.getIdContrat());
        System.out.println("===== STEP C: contract deleted (payments deleted by cascade) =====");
    }
}