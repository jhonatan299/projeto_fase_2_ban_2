package br.com.apostas.api.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

@Document(collection = "opcao_aposta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpcaoAposta {

    @Id
    private Integer codopcao;

    @NotBlank(message = "O resultado/palpite e obrigatorio")
    private String resultado;

    @NotNull(message = "A odd e obrigatoria")
    @DecimalMin(value = "1.01", message = "A odd deve ser estritamente superior a 1.00")
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal odd;

    private String descricao;

    @NotNull(message = "O mercado e obrigatorio")
    @DocumentReference
    private Mercado mercado;
}
