package br.com.apostas.api.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "aposta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Aposta {

    @Id
    private Integer codaposta;

    @Builder.Default
    private String status = "PENDENTE";

    @Builder.Default
    private LocalDateTime dataHora = LocalDateTime.now();

    @NotNull(message = "O valor e obrigatorio")
    @DecimalMin(value = "0.01", message = "O valor da aposta deve ser positivo")
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valor;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valorRetorno;

    @NotNull(message = "O usuario e obrigatorio")
    @DocumentReference
    private Usuario usuario;

    @Builder.Default
    private List<ItemAposta> itens = new ArrayList<>();
}
