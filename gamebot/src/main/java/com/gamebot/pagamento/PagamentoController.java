
package com.gamebot.pagamento;

import com.gamebot.pagamento.dto.CriarPagamentoRequest;
import com.gamebot.pagamento.dto.PagamentoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    // Criar solicitação de pagamento
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponse criar(
            @RequestBody CriarPagamentoRequest request
    ) {
        Pagamento pagamento = pagamentoService.criarPendente(
                request.jogadorId(),
                100L,
                request.titularPix()
        );

        return converterParaResponse(pagamento);
    }

    // Cliente confirma que realizou o Pix
    @PostMapping("/{referencia}/confirmar")
    public PagamentoResponse confirmar(
            @PathVariable UUID referencia
    ) {
        Pagamento pagamento =
                pagamentoService.confirmarPagamento(referencia);

        return converterParaResponse(pagamento);
    }

    // Consultar pagamento pela referência
    @GetMapping("/{referencia}")
    public PagamentoResponse buscar(
            @PathVariable UUID referencia
    ) {
        Pagamento pagamento = pagamentoService.buscarPorReferenciaPublica(
                referencia
        );

        return converterParaResponse(pagamento);
    }

    // Listar pagamentos de um jogador
    @GetMapping("/jogador/{jogadorId}")
    public List<PagamentoResponse> listarPorJogador(
            @PathVariable Long jogadorId
    ) {
        return pagamentoService.listarPorJogador(jogadorId)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    private PagamentoResponse converterParaResponse(
            Pagamento pagamento
    ) {
        return new PagamentoResponse(
                pagamento.getId(),
                pagamento.getReferencia(),
                pagamento.getValorCentavos(),
                pagamento.getTitularPix(),
                pagamento.getStatus(),
                pagamento.getCriadoEm(),
                pagamento.getExpiraEm(),
                pagamento.getConfirmadoEm(),
                pagamento.getAprovadoEm(),
                pagamento.getDecididoEm(),
                pagamento.getMotivoRejeicao()
        );
    }
}

