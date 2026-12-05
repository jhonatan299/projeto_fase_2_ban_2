package br.com.apostas.api.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Participacao {

    private EventoEsportivo evento;

    private Competidor competidor;
}
