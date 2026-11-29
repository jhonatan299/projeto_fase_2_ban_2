package br.com.apostas.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

/**
 * Documento de domínio mapeado para a coleção 'mercado' do MongoDB.
 */
@Document(collection = "mercado")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mercado {

    @Id
    // Chave primária (_id) do mercado de palpites
    private Integer codmercado;

    @NotBlank(message = "O tipo do mercado e obrigatorio")
    private String tipo;

    @NotNull(message = "O status do mercado e obrigatorio")
    @Pattern(regexp = "^(ABERTO|SUSPENSO|FECHADO)$",
             message = "Status invalido (Valores aceitos: ABERTO, SUSPENSO, FECHADO)")
    @Builder.Default
    private String status = "ABERTO";

    @NotNull(message = "O evento esportivo e obrigatorio")
    @DocumentReference
    // Referência ao evento esportivo correspondente (armazena apenas o _id)
    private EventoEsportivo evento;

    public boolean isAberto() {
        return "ABERTO".equalsIgnoreCase(this.status);
    }
}
