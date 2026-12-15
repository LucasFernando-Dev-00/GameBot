
ALTER TABLE pagamentos
    ADD COLUMN titular_pix VARCHAR(150),
    ADD COLUMN expira_em TIMESTAMP WITH TIME ZONE,
    ADD COLUMN confirmado_em TIMESTAMP WITH TIME ZONE,
    ADD COLUMN decidido_em TIMESTAMP WITH TIME ZONE,
    ADD COLUMN administrador_telegram_id BIGINT;

ALTER TABLE pagamentos
DROP CONSTRAINT ck_pagamento_status;

ALTER TABLE pagamentos
    ADD CONSTRAINT ck_pagamento_status
        CHECK (
            status IN (
                       'PENDENTE',
                       'AGUARDANDO_APROVACAO',
                       'APROVADO',
                       'REJEITADO',
                       'EXPIRADO'
                )
            );
