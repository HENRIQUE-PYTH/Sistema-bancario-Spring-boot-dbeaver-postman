package br.com.bank.api.controller;

import br.com.bank.api.entity.Cliente;
import br.com.bank.api.service.ClienteService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cliente")
public class ClienteController {


    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Cliente> findAll(){
        return service.findAll();
    }


    @GetMapping(value = "{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Cliente findById (@PathVariable Long id){
        return service.findById(id);
    }


    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public Cliente create (@RequestBody Cliente cliente){
        return service.create(cliente);
    }


    @PutMapping(value = "{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Cliente update (@PathVariable Long id, @RequestBody Cliente cliente){
        return service.update(id, cliente);
    }


    @DeleteMapping(value = "{id}")
    public ResponseEntity<?> delete (@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
