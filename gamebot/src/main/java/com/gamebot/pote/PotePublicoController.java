
package com.gamebot.pote;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publico/pote")
public class PotePublicoController {

    private final PotePublicoService potePublicoService;

    public PotePublicoController(
            PotePublicoService potePublicoService
    ) {
        this.potePublicoService = potePublicoService;
    }

    @GetMapping
    public PotePublicoDTO consultarPote() {
        return potePublicoService.consultarPoteAtual();
    }
}
