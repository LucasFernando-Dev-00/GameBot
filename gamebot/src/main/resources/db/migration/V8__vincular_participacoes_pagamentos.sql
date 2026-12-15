
ALTER TABLE participacoes
    ADD COLUMN pagamento_id BIGINT;

ALTER TABLE participacoes
    ADD CONSTRAINT fk_participacao_pagamento
        FOREIGN KEY (pagamento_id)
            REFERENCES pagamentos(id);

ALTER TABLE participacoes
    ADD CONSTRAINT uk_participacao_pagamento
        UNIQUE (pagamento_id);

ALTER TABLE participacoes
    ADD CONSTRAINT ck_participacao_pagamento_obrigatorio
        CHECK (pagamento_id IS NOT NULL) NOT VALID;
