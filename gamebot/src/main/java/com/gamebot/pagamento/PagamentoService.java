
package com.gamebot.pagamento;

import com.gamebot.jogador.JogadorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class PagamentoService {

    @Value("${gamebot.admin.telegram-id}")
    private Long adminAutorizadoId;

    private static final ZoneId FUSO_HORARIO =
            ZoneId.of("America/Sao_Paulo");

    private static final LocalTime HORARIO_LIMITE_CRIACAO =
            LocalTime.of(16, 30);

    private static final LocalTime HORARIO_LIMITE_APROVACAO =
            LocalTime.of(17, 15);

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
            Long valorCentavos,
            String titularPix
    ) {

        if (valorCentavos == null || valorCentavos <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O valor do pagamento deve ser maior que zero."
            );
        }

        if (titularPix == null || titularPix.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o nome do titular do Pix."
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

        Instant agora = Instant.now();

        Instant limiteCriacao = LocalDate.now(FUSO_HORARIO)
                .atTime(HORARIO_LIMITE_CRIACAO)
                .atZone(FUSO_HORARIO)
                .toInstant();

        if (!agora.isBefore(limiteCriacao)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "As solicitações de hoje encerraram às 16h30."
            );
        }

        Instant validadeDezMinutos = agora.plusSeconds(600);

        Instant expiraEm = validadeDezMinutos.isBefore(limiteCriacao)
                ? validadeDezMinutos
                : limiteCriacao;

        Pagamento pagamento = new Pagamento(
                jogador,
                valorCentavos,
                titularPix.trim(),
                expiraEm
        );

        return pagamentoRepository.save(pagamento);
    }

    @Transactional(readOnly = true)
    public List<Pagamento> listarPendentes() {

        return pagamentoRepository.findByStatusOrderByCriadoEmAsc(
                StatusPagamento.PENDENTE
        );
    }

    @Transactional(readOnly = true)
    public List<Pagamento> listarAguardandoAprovacao() {

        return pagamentoRepository.findByStatusOrderByCriadoEmAsc(
                StatusPagamento.AGUARDANDO_APROVACAO
        );
    }

    @Transactional
    public Pagamento confirmarPagamento(UUID referencia) {

        Pagamento pagamento = buscarPorReferencia(referencia);

        Instant agora = Instant.now();

        if (pagamento.getExpiraEm() == null
                || !agora.isBefore(pagamento.getExpiraEm())) {

            pagamento.expirar();
            return pagamento;
        }

        try {
            pagamento.confirmarPagamento(agora);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }

        return pagamento;
    }


    @Transactional
    public Pagamento aprovar(
            UUID referencia,
            Long administradorTelegramId
    ) {
        validarAdministrador(administradorTelegramId);
        validarPrazoAdministrativo();

        Pagamento pagamento = buscarPorReferencia(referencia);

        Instant agora = Instant.now();

        validarPrazoDoPagamento(pagamento, agora);

        try {
            pagamento.aprovar(administradorTelegramId, agora);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }

        return pagamento;
    }



    @Transactional
    public Pagamento rejeitar(
            UUID referencia,
            String motivo,
            Long administradorTelegramId
    ) {

        validarAdministrador(administradorTelegramId);
        validarPrazoAdministrativo();

        if (motivo == null || motivo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o motivo da rejeição."
            );
        }

        Pagamento pagamento = buscarPorReferencia(referencia);

        Instant agora = Instant.now();

        validarPrazoDoPagamento(pagamento, agora);

        try {
            pagamento.rejeitar(
                    motivo.trim(),
                    administradorTelegramId,
                    agora
            );
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }

        return pagamento;
    }


    private void validarPrazoAdministrativo() {

        Instant agora = Instant.now();

        Instant limite = LocalDate.now(FUSO_HORARIO)
                .atTime(HORARIO_LIMITE_APROVACAO)
                .atZone(FUSO_HORARIO)
                .toInstant();

        if (!agora.isBefore(limite)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O prazo para aprovação dos pagamentos encerrou às 17h15."
            );
        }
    }

    private Pagamento buscarPorReferencia(UUID referencia) {

        return pagamentoRepository.findByReferencia(referencia)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pagamento não encontrado."
                ));
    }


    @Transactional(readOnly = true)
    public Pagamento buscarPorReferenciaPublica(UUID referencia) {
        return buscarPorReferencia(referencia);
    }

    @Transactional(readOnly = true)
    public List<Pagamento> listarPorJogador(Long jogadorId) {
        return pagamentoRepository.findByJogadorIdOrderByCriadoEmDesc(
                jogadorId
        );
    }


    @Transactional
    public int expirarPagamentosVencidos() {

        Instant agora = Instant.now();

        List<Pagamento> pagamentos = pagamentoRepository
                .findByStatusAndExpiraEmLessThanEqual(
                        StatusPagamento.PENDENTE,
                        agora
                );

        for (Pagamento pagamento : pagamentos) {
            pagamento.expirar();
        }

        return pagamentos.size();
    }

    @Transactional
    public int expirarAprovacoesVencidas() {

        Instant agora = Instant.now();

        List<Pagamento> pagamentos = pagamentoRepository
                .findByStatusOrderByCriadoEmAsc(
                        StatusPagamento.AGUARDANDO_APROVACAO
                );

        int quantidade = 0;

        for (Pagamento pagamento : pagamentos) {

            if (pagamento.getConfirmadoEm() == null) {
                continue;
            }

            LocalDate dataConfirmacao = LocalDate.ofInstant(
                    pagamento.getConfirmadoEm(),
                    FUSO_HORARIO
            );

            Instant limiteAprovacao = dataConfirmacao
                    .atTime(HORARIO_LIMITE_APROVACAO)
                    .atZone(FUSO_HORARIO)
                    .toInstant();

            if (!agora.isBefore(limiteAprovacao)) {
                pagamento.expirar();
                quantidade++;
            }
        }

        return quantidade;
    }

    private void validarPrazoDoPagamento(Pagamento pagamento, Instant agora) {

        if (pagamento.getConfirmadoEm() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Pagamento sem data de confirmação."
            );
        }

        Instant limite = LocalDate
                .ofInstant(pagamento.getConfirmadoEm(), FUSO_HORARIO)
                .atTime(HORARIO_LIMITE_APROVACAO)
                .atZone(FUSO_HORARIO)
                .toInstant();

        if (!agora.isBefore(limite)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O prazo para aprovação deste pagamento expirou."
            );
        }
    }

    private void validarAdministrador(Long administradorTelegramId) {

        if (administradorTelegramId == null ||
                !administradorTelegramId.equals(adminAutorizadoId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para realizar esta operação."
            );
        }
    }

}

