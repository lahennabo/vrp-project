package com.vrp.service;

import com.vrp.entite.Client;
import com.vrp.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> obtenirTousLesClients() {
        return clientRepository.findByEstActifTrue();
    }

    public Optional<Client> obtenirClientParId(Long id) {
        return clientRepository.findById(id);
    }

    public List<Client> obtenirClientsParVille(String ville) {
        return clientRepository.findByVille(ville);
    }

    public Client creerClient(Client client) {
        return clientRepository.save(client);
    }

    public Client mettreAJourClient(Long id, Client client) {
        client.setId(id);
        return clientRepository.save(client);
    }

    public void supprimerClient(Long id) {
        Optional<Client> client = clientRepository.findById(id);
        client.ifPresent(c -> {
            c.setEstActif(false);
            clientRepository.save(c);
        });
    }
}
