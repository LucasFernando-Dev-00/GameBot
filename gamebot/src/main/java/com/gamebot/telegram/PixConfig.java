
package com.gamebot.pagamento;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PixConfig {

    private final boolean habilitado;
    private final long valorCentavos;
    private final String chave;
    private final String titular;
    private final String instituicao;

    public PixConfig(
            @Value("${gamebot.pagamento.habilitado:false}")
            boolean habilitado,

            @Value("${gamebot.pagamento.valor-centavos:100}")
            long valorCentavos,

            @Value("${gamebot.pix.chave:}")
            String chave,

            @Value("${gamebot.pix.titular:}")
            String titular,

            @Value("${gamebot.pix.instituicao:}")
            String instituicao
    ) {
        this.habilitado = habilitado;
        this.valorCentavos = valorCentavos;
        this.chave = chave;
        this.titular = titular;
        this.instituicao = instituicao;
    }

    public boolean isHabilitado() {
        return habilitado;
    }

    public long getValorCentavos() {
        return valorCentavos;
    }

    public String getChave() {
        return chave;
    }

    public String getTitular() {
        return titular;
    }

    public String getInstituicao() {
        return instituicao;
    }

    public boolean estaConfigurado() {
        return chave != null && !chave.isBlank()
                && titular != null && !titular.isBlank()
                && instituicao != null && !instituicao.isBlank()
                && valorCentavos > 0;
    }
}

