package com.gamebot.resultado;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResultadoConsultaService {

    private final ResultadoRepository resultadoRepository;

    public ResultadoConsultaService(
            ResultadoRepository resultadoRepository
    ) {
        this.resultadoRepository = resultadoRepository;
    }

    @Transactional(readOnly = true)
    public List<ResultadoPublicoDTO> buscarUltimosDez() {

        return resultadoRepository
                .buscarResultadosRecentes(PageRequest.of(0, 10))
                .stream()
                .map(resultado -> new ResultadoPublicoDTO(
                        resultado.getRodada().getDataSorteio(),
                        List.of(
                                resultado.getNumero1(),
                                resultado.getNumero2(),
                                resultado.getNumero3(),
                                resultado.getNumero4(),
                                resultado.getNumero5()
                        )
                ))
                .toList();
    }
}
