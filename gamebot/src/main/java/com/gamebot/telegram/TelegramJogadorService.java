
package com.gamebot.telegram;

import com.gamebot.jogador.Jogador;
import com.gamebot.jogador.JogadorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TelegramJogadorService {

    private final TelegramJogadorRepository telegramRepository;
    private final JogadorRepository jogadorRepository;

    public TelegramJogadorService(
            TelegramJogadorRepository telegramRepository,
            JogadorRepository jogadorRepository
    ) {
        this.telegramRepository = telegramRepository;
        this.jogadorRepository = jogadorRepository;
    }

    @Transactional
    public TelegramJogador vincular(
            Long jogadorId,
            Long telegramUserId,
            Long chatId
    ) {

        Jogador jogador = jogadorRepository.findById(jogadorId)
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

        var vinculoExistente =
                telegramRepository.findByTelegramUserId(telegramUserId);

        if (vinculoExistente.isPresent()) {

            TelegramJogador vinculo = vinculoExistente.get();

            if (!vinculo.getJogador().getId().equals(jogadorId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Esta conta do Telegram já pertence a outro jogador."
                );
            }

            vinculo.atualizarChatId(chatId);

            return vinculo;
        }

        TelegramJogador novoVinculo = new TelegramJogador(
                jogador,
                telegramUserId,
                chatId
        );

        return telegramRepository.save(novoVinculo);
    }

    public boolean pertenceAoJogador(
            Long jogadorId,
            Long telegramUserId
    ) {
        return telegramRepository
                .existsByJogadorIdAndTelegramUserIdAndAtivoTrue(
                        jogadorId,
                        telegramUserId
                );
    }

}

