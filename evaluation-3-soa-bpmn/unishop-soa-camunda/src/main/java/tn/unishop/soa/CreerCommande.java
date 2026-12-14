package tn.unishop.soa;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import java.util.Map;

// Tache "Creer la commande" : consomme le service REST POST /api/commandes
@Component("creerCommande")
public class CreerCommande implements JavaDelegate {

    private final RestClient api = RestClient.create("http://localhost:8081");

    @Override
    public void execute(DelegateExecution execution) {
        // Corps JSON construit a partir des variables du processus
        Map<String, Object> demande = Map.of(
                "nom", execution.getVariable("nom"),
                "email", execution.getVariable("email"),
                "produitId", execution.getVariable("produitId"),
                "quantite", execution.getVariable("quantite"));
        try {
            Map<?, ?> reponse = api.post().uri("/api/commandes").body(demande).retrieve().body(Map.class);
            execution.setVariable("commandeId", String.valueOf(reponse.get("commandeId")));
            execution.setVariable("montantTotal", String.valueOf(reponse.get("montantTotal")));
            execution.setVariable("message", "Commande confirmee");
        } catch (HttpClientErrorException e) {
            // Refus de l'API (400, 404, 409) : le processus suit le chemin d'erreur
            execution.setVariable("message", "Refus de l'API : " + e.getStatusCode());
            throw new BpmnError("COMMANDE_REFUSEE");
        }
    }
}
