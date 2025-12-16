package br.com.bank.api.controller;


import br.com.bank.api.entity.Conta;
import br.com.bank.api.service.ContaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/conta")
public class ContaController {


    private final ContaService service;

    public ContaController(ContaService service) {
        this.service = service;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Conta> findAll(){
        return service.findAll();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Conta findById(@PathVariable Long id){
        return service.findById(id);
    }

    @PostMapping("/cliente/{clienteId}")
    public Conta create(@PathVariable Long clienteId,
                        @RequestBody Conta conta) {
        return service.create(clienteId, conta);
    }


    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Conta updating (@PathVariable Long id, @RequestBody Conta conta){
        return service.update(id, conta);
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<?> delete (@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/{id}/sacar")
    public Conta sacar(@PathVariable Long id, @RequestParam BigDecimal valor){
        return service.sacar(id, valor);
    }

    @PatchMapping(value = "/{id}/depositar")
    public Conta depositar (@PathVariable Long id, @RequestParam BigDecimal valor){
        return service.depositar(id, valor);
    }

    @PatchMapping("/transferir")
    public void transferencia(@RequestParam Long origemId,
                              @RequestParam Long destinoId,
                              @RequestParam BigDecimal valor) {
        service.transferencia(origemId, destinoId, valor);
    }

}
