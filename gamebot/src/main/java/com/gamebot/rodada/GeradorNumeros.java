
package com.gamebot.rodada;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class GeradorNumeros {

    private final SecureRandom random = new SecureRandom();

    public List<Integer> gerar() {

        List<Integer> numeros = new ArrayList<>();

        for (int i = 1; i <= 15; i++) {
            numeros.add(i);
        }

        Collections.shuffle(numeros, random);

        return numeros.subList(0, 5)
                .stream()
                .sorted()
                .toList();
    }
}

