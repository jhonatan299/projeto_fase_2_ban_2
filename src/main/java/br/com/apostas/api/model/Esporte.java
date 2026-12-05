package br.com.apostas.api.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "esporte")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Esporte {

    @Id
    private Integer codesporte;

    @NotBlank(message = "O nome do esporte e obrigatorio")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
    private String nome;

    @NotNull(message = "O numero maximo de competidores por evento e obrigatorio")
    @Min(value = 2, message = "O numero maximo de competidores deve ser no minimo 2")
    @Builder.Default
    private Integer maxCompetidoresEvento = 2;
}
