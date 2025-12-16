package br.com.bank.api.service;

import br.com.bank.api.entity.Cliente;
import br.com.bank.api.exceptions.ClienteNotFoundException;
import br.com.bank.api.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    ClienteRepository repository;
    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<Cliente> findAll(){
        return repository.findAll();
    }

    public Cliente findById(Long id){
        return repository.findById(id)
                .orElseThrow(()-> new ClienteNotFoundException("Not account found"));
    }

    public Cliente create(Cliente cliente){
        return repository.save(cliente);
    }

    public Cliente update (Long id, Cliente cliente){
        Cliente entity = repository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException("Not account found"));
        entity.setNome(cliente.getNome());
        return repository.save(entity);
    }

    public void delete(Long id){
        Cliente cliente = repository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException("Not account found"));
        repository.delete(cliente);
    }
}
