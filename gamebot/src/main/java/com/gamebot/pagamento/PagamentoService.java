
package com.gamebot.pagamento;

import com.gamebot.jogador.JogadorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final JogadorRepository jogadorRepository;

    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            JogadorRepository jogadorRepository
    ) {
        this.pagamentoRepository = pagamentoRepository;
        this.jogadorRepository = jogadorRepository;
    }

    @Transactional
    public Pagamento criarPendente(
            Long jogadorId,
            Long valorCentavos
    ) {

        if (valorCentavos == null || valorCentavos <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O valor do pagamento deve ser maior que zero."
            );
        }

        var jogador = jogadorRepository.findById(jogadorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Jogador não encontrado."
                ));

        if (!jogador.isAtivo()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este jogador está desativado."
            );
        }

        Pagamento pagamento = new Pagamento(
                jogador,
                valorCentavos
        );

        return pagamentoRepository.save(pagamento);
    }

    @Transactional(readOnly = true)
    public List<Pagamento> listarPendentes() {

        return pagamentoRepository.findByStatusOrderByCriadoEmAsc(
                StatusPagamento.PENDENTE
        );
    }

    @Transactional
    public Pagamento aprovar(UUID referencia) {

        Pagamento pagamento = buscarPorReferencia(referencia);

        try {
            pagamento.aprovar();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }

        return pagamento;
    }

    @Transactional
    public Pagamento rejeitar(UUID referencia, String motivo) {

        if (motivo == null || motivo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o motivo da rejeição."
            );
        }

        Pagamento pagamento = buscarPorReferencia(referencia);

        try {
            pagamento.rejeitar(motivo.trim());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }

        return pagamento;
    }

    private Pagamento buscarPorReferencia(UUID referencia) {

        return pagamentoRepository.findByReferencia(referencia)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pagamento não encontrado."
                ));
    }
}

