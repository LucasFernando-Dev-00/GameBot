package com.gamebot.rodada;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.LocalTime;
import java.time.ZonedDateTime;

@Service
public class RodadaService {

    private final RodadaRepository repository;

    public RodadaService(RodadaRepository repository) {
        this.repository = repository;
    }

    public Rodada criar(Instant dataSorteio) {

        if (dataSorteio == null || !dataSorteio.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data do sorteio deve ser futura."
            );
        }

        Rodada rodada = new Rodada(dataSorteio);

        return repository.save(rodada);
    }

    public List<Rodada> listarTodas() {
        return repository.findAll();
    }

    public Rodada buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rodada não encontrada."
                ));
    }

    public Rodada buscarProximaRodadaDisponivel() {

        return repository
                .findFirstByStatusAndDataSorteioAfterOrderByDataSorteioAsc(
                        StatusRodada.AGUARDANDO,
                        Instant.now()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Não existe uma próxima rodada disponível."
                ));
    }

    public void criarRodadaDiariaSeNecessario() {

        ZoneId zona = ZoneId.of("America/Sao_Paulo");

        ZonedDateTime agora = ZonedDateTime.now(zona);

        LocalDate hoje = agora.toLocalDate();

        LocalTime horarioSorteio = LocalTime.of(17, 30);

        if (!agora.toLocalTime().isBefore(horarioSorteio)) {
            hoje = hoje.plusDays(1);
        }

        Instant dataSorteio = hoje
                .atTime(horarioSorteio)
                .atZone(zona)
                .toInstant();

        Instant inicioDoDia = hoje
                .atStartOfDay(zona)
                .toInstant();

        Instant inicioDoProximoDia = hoje
                .plusDays(1)
                .atStartOfDay(zona)
                .toInstant();

        boolean jaExiste = repository
                .existsByDataSorteioGreaterThanEqualAndDataSorteioLessThan(
                        inicioDoDia,
                        inicioDoProximoDia
                );

        if (!jaExiste) {
            repository.save(new Rodada(dataSorteio));
        }
    }
}
