package sn.sunuxam.concours.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.sunuxam.concours.model.*;
import sn.sunuxam.concours.repository.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ConcoursRepository concoursRepository;
    private final EpreuveRepository epreuveRepository;
    private final CandidatureRepository candidatureRepository;
    private final NoteRepository noteRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Garantir que l'administrateur existe toujours avec le mot de passe admin123
        User admin = userRepository.findByEmail("admin@sunuxam.sn").orElse(null);
        if (admin == null) {
            admin = User.builder()
                    .nom("Diop")
                    .prenom("Moustapha")
                    .email("admin@sunuxam.sn")
                    .telephone("+221 77 123 45 67")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ROLE_ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
            log.info("Compte Administrateur (admin@sunuxam.sn / admin123) créé avec succès !");
        } else {
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setActive(true);
            userRepository.save(admin);
        }

        // Garantir que candidat1 existe toujours avec candidat123
        User candidat1 = userRepository.findByEmail("moussa.fall@sunuxam.sn").orElse(null);
        if (candidat1 == null) {
            candidat1 = User.builder()
                    .nom("Fall")
                    .prenom("Moussa")
                    .email("moussa.fall@sunuxam.sn")
                    .telephone("+221 77 890 12 34")
                    .password(passwordEncoder.encode("candidat123"))
                    .role(Role.ROLE_CANDIDAT)
                    .active(true)
                    .build();
            userRepository.save(candidat1);
            log.info("Compte Candidat (moussa.fall@sunuxam.sn / candidat123) créé avec succès !");
        } else {
            candidat1.setPassword(passwordEncoder.encode("candidat123"));
            candidat1.setActive(true);
            userRepository.save(candidat1);
        }

        User candidat2 = userRepository.findByEmail("fatou.diagne@sunuxam.sn").orElse(null);
        if (candidat2 == null) {
            candidat2 = User.builder()
                    .nom("Diagne")
                    .prenom("Fatou")
                    .email("fatou.diagne@sunuxam.sn")
                    .telephone("+221 78 234 56 78")
                    .password(passwordEncoder.encode("candidat123"))
                    .role(Role.ROLE_CANDIDAT)
                    .active(true)
                    .build();
            userRepository.save(candidat2);
        } else {
            candidat2.setPassword(passwordEncoder.encode("candidat123"));
            candidat2.setActive(true);
            userRepository.save(candidat2);
        }

        User candidat3 = userRepository.findByEmail("amadou.ba@sunuxam.sn").orElse(null);
        if (candidat3 == null) {
            candidat3 = User.builder()
                    .nom("Ba")
                    .prenom("Amadou")
                    .email("amadou.ba@sunuxam.sn")
                    .telephone("+221 70 345 67 89")
                    .password(passwordEncoder.encode("candidat123"))
                    .role(Role.ROLE_CANDIDAT)
                    .active(true)
                    .build();
            userRepository.save(candidat3);
        } else {
            candidat3.setPassword(passwordEncoder.encode("candidat123"));
            candidat3.setActive(true);
            userRepository.save(candidat3);
        }

        if (concoursRepository.count() > 0) {
            log.info("Données de concours déjà présentes.");
            return;
        }

        // 3. Concours 1: ENA 2026
        Concours c1 = Concours.builder()
                .titre("Concours Direct d'Entrée à l'ENA (Cycle Supérieur) - 2026")
                .description("Le concours d'entrée à l'École Nationale d'Administration du Sénégal forme les hauts fonctionnaires de l'État dans les sections Administration Générale, Diplomatie, Travail et Sécurité Sociale.")
                .conditions("Être de nationalité sénégalaise, être titulaire d'un Master 2 ou diplôme équivalent, être âgé de 18 ans au moins et de 33 ans au plus.")
                .filiere("Administration Publique & Diplomatie")
                .dateOuverture(LocalDate.now().minusDays(10))
                .dateCloture(LocalDate.now().plusMonths(1))
                .dateDeliberation(LocalDate.now().plusMonths(2))
                .placesDisponibles(15)
                .statut(StatutConcours.OUVERT)
                .epreuves(new ArrayList<>())
                .build();

        c1.getEpreuves().add(Epreuve.builder().intitule("Culture Générale et Enjeux Contemporains").coefficient(3.0).dureeMinutes(240).noteEliminatoire(5.0).concours(c1).build());
        c1.getEpreuves().add(Epreuve.builder().intitule("Droit Public & Droit Constitutionnel").coefficient(4.0).dureeMinutes(240).noteEliminatoire(7.0).concours(c1).build());
        c1.getEpreuves().add(Epreuve.builder().intitule("Économie Générale & Finances Publiques").coefficient(3.0).dureeMinutes(180).noteEliminatoire(6.0).concours(c1).build());

        // 4. Concours 2: Ingénieurs d'État en Informatique
        Concours c2 = Concours.builder()
                .titre("Recrutement d'Ingénieurs de Conception en Informatique - Ministère du Numérique")
                .description("Recrutement national d'ingénieurs en développement logiciel, cybersécurité et administration systèmes pour la digitalisation des services publics sénégalais.")
                .conditions("Diplôme d'ingénieur d'État ou Master 2 en Informatique, génie logiciel, réseaux ou cybersécurité.")
                .filiere("Génie Logiciel & Systèmes d'Information")
                .dateOuverture(LocalDate.now().minusDays(20))
                .dateCloture(LocalDate.now().plusDays(15))
                .dateDeliberation(LocalDate.now().plusMonths(1))
                .placesDisponibles(20)
                .statut(StatutConcours.OUVERT)
                .epreuves(new ArrayList<>())
                .build();

        c2.getEpreuves().add(Epreuve.builder().intitule("Algorithmique, Structures de Données & Architecture").coefficient(4.0).dureeMinutes(180).noteEliminatoire(8.0).concours(c2).build());
        c2.getEpreuves().add(Epreuve.builder().intitule("Bases de Données & Sécurité des Systèmes").coefficient(3.0).dureeMinutes(120).noteEliminatoire(7.0).concours(c2).build());
        c2.getEpreuves().add(Epreuve.builder().intitule("Entretien Technique & Oral Professionnel").coefficient(3.0).dureeMinutes(30).noteEliminatoire(8.0).concours(c2).build());

        // 5. Concours 3: ESP Master Génie Logiciel
        Concours c3 = Concours.builder()
                .titre("Sélection Master Génie Logiciel - École Supérieure Polytechnique de Dakar (ESP)")
                .description("Concours sélectif pour intégrer le Master Professionnel en Génie Logiciel et Cloud Computing à l'ESP.")
                .conditions("Licence 3 en informatique ou équivalent avec une moyenne minimale de 12/20.")
                .filiere("Sciences des Données et Logiciel")
                .dateOuverture(LocalDate.now().minusDays(30))
                .dateCloture(LocalDate.now().minusDays(2))
                .dateDeliberation(LocalDate.now().minusDays(1))
                .placesDisponibles(10)
                .statut(StatutConcours.RESULTATS_PUBLIES)
                .epreuves(new ArrayList<>())
                .build();

        c3.getEpreuves().add(Epreuve.builder().intitule("Programmation Avancée & Conception").coefficient(4.0).dureeMinutes(180).noteEliminatoire(8.0).concours(c3).build());
        c3.getEpreuves().add(Epreuve.builder().intitule("Mathématiques Appliquées à l'Informatique").coefficient(2.0).dureeMinutes(120).noteEliminatoire(6.0).concours(c3).build());
        c3.getEpreuves().add(Epreuve.builder().intitule("Anglais Technique").coefficient(1.0).dureeMinutes(90).noteEliminatoire(5.0).concours(c3).build());

        concoursRepository.saveAll(List.of(c1, c2, c3));

        // 6. Candidatures pour c2 (Moussa Fall, Fatou Diagne)
        Candidature cand1 = Candidature.builder()
                .candidat(candidat1)
                .concours(c2)
                .numeroDossier("SNX-2026-002-A18F92")
                .statut(StatutCandidature.DOSSIER_VALIDE)
                .build();
        candidatureRepository.save(cand1);

        Candidature cand2 = Candidature.builder()
                .candidat(candidat2)
                .concours(c2)
                .numeroDossier("SNX-2026-002-B72K44")
                .statut(StatutCandidature.DOSSIER_VALIDE)
                .build();
        candidatureRepository.save(cand2);

        // 7. Candidatures pour c3 avec délibération et notes déjà renseignées
        Candidature cand3 = Candidature.builder()
                .candidat(candidat1)
                .concours(c3)
                .numeroDossier("SNX-2026-003-C99P11")
                .statut(StatutCandidature.ADMIS)
                .moyenneGenerale(16.5)
                .rang(1)
                .build();
        candidatureRepository.save(cand3);

        Candidature cand4 = Candidature.builder()
                .candidat(candidat2)
                .concours(c3)
                .numeroDossier("SNX-2026-003-D88M33")
                .statut(StatutCandidature.ADMIS)
                .moyenneGenerale(15.0)
                .rang(2)
                .build();
        candidatureRepository.save(cand4);

        Candidature cand5 = Candidature.builder()
                .candidat(candidat3)
                .concours(c3)
                .numeroDossier("SNX-2026-003-E77X55")
                .statut(StatutCandidature.LISTE_ATTENTE)
                .moyenneGenerale(13.8)
                .rang(3)
                .build();
        candidatureRepository.save(cand5);

        // Notes pour cand3
        Epreuve ep1_c3 = c3.getEpreuves().get(0);
        Epreuve ep2_c3 = c3.getEpreuves().get(1);
        Epreuve ep3_c3 = c3.getEpreuves().get(2);

        noteRepository.save(Note.builder().candidature(cand3).epreuve(ep1_c3).valeur(17.0).appreciation("Excellente maîtrise").build());
        noteRepository.save(Note.builder().candidature(cand3).epreuve(ep2_c3).valeur(15.5).appreciation("Très bon travail").build());
        noteRepository.save(Note.builder().candidature(cand3).epreuve(ep3_c3).valeur(16.0).appreciation("Très fluide").build());

        // Notes pour cand4
        noteRepository.save(Note.builder().candidature(cand4).epreuve(ep1_c3).valeur(15.0).appreciation("Bonne logique").build());
        noteRepository.save(Note.builder().candidature(cand4).epreuve(ep2_c3).valeur(14.5).appreciation("Satisfaisant").build());
        noteRepository.save(Note.builder().candidature(cand4).epreuve(ep3_c3).valeur(16.0).appreciation("Bien").build());

        // Notes pour cand5
        noteRepository.save(Note.builder().candidature(cand5).epreuve(ep1_c3).valeur(14.0).appreciation("Assez bien").build());
        noteRepository.save(Note.builder().candidature(cand5).epreuve(ep2_c3).valeur(13.0).appreciation("Moyen").build());
        noteRepository.save(Note.builder().candidature(cand5).epreuve(ep3_c3).valeur(14.5).appreciation("Bien").build());

        log.info("Données et comptes garantis dans SunuXam !");
    }
}
