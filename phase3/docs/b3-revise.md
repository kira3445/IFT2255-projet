# B3 révisé : noms des classes du code

Les 25 cas de la phase 2, avec la classe réellement testée. Une seule commande : `mvn -f phase3/application/pom.xml test`.

| Test | Exigence | Nom dans B3 (phase 2) | Nom dans le code | Classe de test |
|---|---|---|---|---|
| T01 à T03 | E1 | VerificateurPrealables.verifierPrealables | ContrainteService.verifierPrealables | ContrainteServiceTest |
| T04, T05 | E2 | ValidateurHoraire.detecterConflit | ContrainteService.verifierHoraire | ContrainteServiceTest |
| T06, T07 | E3 | ValidateurCredits.verifierPlafond | ContrainteService.verifierPlafond | ContrainteServiceTest |
| T08 | E3 | ValidateurCredits.verifierBloc | ContrainteService.verifierBlocs | ContrainteServiceTest |
| T09 | E3 | PlanSession.ajouterSection, retirerSection | PlanSession.ajouter, retirer | PlanSessionTest |
| T10 | E4 | VerificateurTempsPlein.verifierTempsPlein | ContrainteService.verifierTempsPlein | ContrainteServiceTest |
| T11 à T13 | E5 | VerificateurDateLimite.verifierDateLimite | ContrainteService.verifierDateLimite | ContrainteServiceTest |
| T14 | E6 | Section.estComplete | Section.estComplete | SectionTest |
| T15 | E6 | GestionnaireDemandes.traiterReponse | DemandeService.traiterReponse | SamyTest |
| T16, T17 | E7 | GestionnaireDemandes.verifierExpirations | DemandeService.verifierExpirations | SamyTest |
| T18 | E8 | VerificateurCharge.verifierCharge | ContrainteService.verifierCharge | ContrainteServiceTest |
| T19 | E9 | ServiceOffre.consulterOffre | OffreService.consulterOffre | OffreServiceTest |
| T20 | E10 | CalculateurCharge.calculerCharge | CalculateurCharge.calculerCharge | CalculateurChargeTest |
| T21 | E10 | ServiceAvis.peutPublier | ProfilService.peutPublier | SamyTest |
| T22 | E11 | ServiceOffre.consulterOffre | OffreService.consulterOffre | OffreServiceTest |
| T23 | E12 | RepertoireClient.obtenirCatalogue | RepertoireClient.obtenirCatalogue | RepertoireClientTest |
| T24 | E13 | GenerateurPlan.suggererPlan | PlanService.suggererPlan | PlanServiceTest |
| T25 | E14 | OffreEncadrant.estComplete | DemandeService.soumettreDemande (refus si offre complète) | SamyTest |

PlanServiceTest contient aussi 7 tests de chemins normaux et d'échec pour ajouter, valider et retirer.
