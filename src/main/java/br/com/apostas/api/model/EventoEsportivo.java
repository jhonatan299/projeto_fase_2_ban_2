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

@Document(collection = "evento_esportivo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventoEsportivo {

    @Id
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
    private Competicao competicao;

    @DocumentReference
    @Builder.Default
    private List<Competidor> competidores = new ArrayList<>();
}
