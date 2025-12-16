package br.com.bank.api.service;

import br.com.bank.api.entity.Cliente;
import br.com.bank.api.entity.Conta;
import br.com.bank.api.entity.TipoTransacao;
import br.com.bank.api.entity.Transacao;
import br.com.bank.api.exceptions.ClienteNotFoundException;
import br.com.bank.api.exceptions.ContaNotFoundException;
import br.com.bank.api.exceptions.SaldoInsuficienteException;
import br.com.bank.api.exceptions.ValorInvalidoException;
import br.com.bank.api.repository.ClienteRepository;
import br.com.bank.api.repository.ContaRepository;
import br.com.bank.api.repository.TransacaoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContaService {

    private final ClienteRepository clienteRepository;
    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;

    public ContaService(ClienteRepository cliereposy, ContaRepository contreposy, TransacaoRepository transactionreposy) {
        this.clienteRepository = cliereposy;
        this.contaRepository = contreposy;
        this.transacaoRepository = transactionreposy;
    }

    public List<Conta> findAll(){
        return contaRepository.findAll();
    }

    public Conta findById(Long id){
        return contaRepository.findById(id)
                .orElseThrow(()-> new ContaNotFoundException("not account found"));
    }

    public Conta create(Long id, Conta conta){
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException("Customer not found"));
        conta.setCliente(cliente);
        cliente.getContas().add(conta);
        return contaRepository.save(conta);
    }

    public Conta update (Long id, Conta conta){
        Conta entity = contaRepository.findById(id)
                .orElseThrow(()-> new ContaNotFoundException("Not account found"));
        entity.setTitular(conta.getTitular());
        return contaRepository.save(entity);
    }

    public void delete(Long id){
        Conta conta = contaRepository.findById(id)
                .orElseThrow(()-> new ContaNotFoundException("Not account found"));
        contaRepository.delete(conta);
    }

    @Transactional
    public Conta sacar(Long contaId, BigDecimal valor){
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(()-> new ContaNotFoundException("Not account found"));

        if (conta.getSaldo() == null) {
            conta.setSaldo(BigDecimal.ZERO);
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0){
            throw new ValorInvalidoException("O valor " + valor + " e invalido");
        }

        if (conta.getSaldo().compareTo(valor) < 0){
            throw new SaldoInsuficienteException(conta.getSaldo(), valor);
        }

        conta.setSaldo(conta.getSaldo().subtract(valor));
        Transacao transacao = new Transacao(TipoTransacao.SAQUE);
        transacao.setContaOrigem(conta);
        transacao.setContaDestino(null);
        transacao.setValor(valor);
        transacao.setDataHora(LocalDateTime.now());
        conta.getTransacoesOrigem().add(transacao);
        transacaoRepository.save(transacao);
        return contaRepository.save(conta);
    }

    @Transactional
    public Conta depositar (Long contaId, BigDecimal valor){
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(()-> new ContaNotFoundException("Not account found"));

        if (conta.getSaldo() == null) {
            conta.setSaldo(BigDecimal.ZERO);
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0){
            throw new ValorInvalidoException("O valor " + valor + " e invalido");
        }
        conta.setSaldo(conta.getSaldo().add(valor));
        Transacao transacao = new Transacao(TipoTransacao.DEPOSITO);
        transacao.setContaOrigem(conta);
        transacao.setContaDestino(null);
        transacao.setValor(valor);
        transacao.setDataHora(LocalDateTime.now());
        conta.getTransacoesOrigem().add(transacao);
        transacaoRepository.save(transacao);
        return contaRepository.save(conta);
    }

    @Transactional
    public void transferencia(Long origemId, Long destinoId, BigDecimal valor) {

        if (origemId.equals(destinoId)) {
            throw new ValorInvalidoException("Não é possível transferir para a mesma conta");
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValorInvalidoException("O valor da transferência deve ser positivo");
        }

        Conta origem = contaRepository.findById(origemId)
                .orElseThrow(() -> new ContaNotFoundException("Essa conta " + origemId + " não existe"));

        Conta destino = contaRepository.findById(destinoId)
                .orElseThrow(() -> new ContaNotFoundException("Essa conta " + destinoId + " não existe"));

        if (origem.getSaldo().compareTo(valor) < 0) {
            throw new SaldoInsuficienteException(origem.getSaldo(), valor);
        }

        origem.setSaldo(origem.getSaldo().subtract(valor));
        destino.setSaldo(destino.getSaldo().add(valor));

        contaRepository.save(origem);
        contaRepository.save(destino);

        Transacao transacao = new Transacao(TipoTransacao.TRANSFERENCIA);
        transacao.setContaOrigem(origem);
        transacao.setContaDestino(destino);
        transacao.setValor(valor);
        transacao.setDataHora(LocalDateTime.now());

        transacaoRepository.save(transacao);
    }


}
