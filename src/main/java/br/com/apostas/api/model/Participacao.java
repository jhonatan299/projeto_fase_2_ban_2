package br.com.apostas.api.model;

import lombok.*;

/**
 * Visão da relação N:N entre Evento e Competidor.
 * No MongoDB não existe coleção própria: os competidores ficam no array 'evento_esportivo.competidores'.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Participacao {

    // Evento esportivo que contém o competidor
    private EventoEsportivo evento;

    // Competidor participante
    private Competidor competidor;
}
