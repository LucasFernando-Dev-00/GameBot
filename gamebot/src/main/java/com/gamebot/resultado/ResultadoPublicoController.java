package com.gamebot.resultado;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/publico/resultados")
public class ResultadoPublicoController {

    private final ResultadoConsultaService consultaService;

    public ResultadoPublicoController(
            ResultadoConsultaService consultaService
    ) {
        this.consultaService = consultaService;
    }

    @GetMapping
    public List<ResultadoPublicoDTO> buscarResultados() {
        return consultaService.buscarUltimosDez();
    }
}
