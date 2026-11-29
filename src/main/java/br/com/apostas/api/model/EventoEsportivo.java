package br.com.apostas.api.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Documento de domínio mapeado para a coleção 'evento_esportivo' do MongoDB.
 */
@Document(collection = "evento_esportivo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventoEsportivo {

    @Id
    // Chave primária (_id) da partida
    private Integer codevento;

    private String descricao;

    @NotNull(message = "A data e hora do evento e obrigatoria")
    private LocalDateTime dataHora;

    @NotNull(message = "O status e obrigatorio")
    @Pattern(regexp = "^(AGENDADO|AO_VIVO|FINALIZADO|CANCELADO)$",
             message = "Status invalido (Valores aceitos: AGENDADO, AO_VIVO, FINALIZADO, CANCELADO)")
    private String status;

    @NotNull(message = "A competicao e obrigatoria")
    @DocumentReference
    // Referência ao torneio ao qual o evento pertence (armazena apenas o _id)
    private Competicao competicao;

    @DocumentReference
    @Builder.Default
    // Participantes do evento: substitui a tabela associativa N:N 'participacao' por um array de _ids
    private List<Competidor> competidores = new ArrayList<>();
}
