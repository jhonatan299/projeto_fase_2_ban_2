package br.com.apostas.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento de domínio mapeado para a coleção 'competidor' do MongoDB (times e atletas).
 */
@Document(collection = "competidor")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competidor {

    @Id
    // Chave primária (_id) do competidor
    private Integer codcompetidor;

    @NotBlank(message = "O nome do competidor e obrigatorio")
    private String nome;

    @NotBlank(message = "O tipo e obrigatorio (TIME ou INDIVIDUAL)")
    @Pattern(regexp = "^(TIME|INDIVIDUAL)$", message = "O tipo deve ser TIME ou INDIVIDUAL")
    private String tipo;
}
