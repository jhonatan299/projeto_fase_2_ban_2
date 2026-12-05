package br.com.apostas.api.model;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemAposta {

    private Integer coditem;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal oddcadastrada;

    @Builder.Default
    private String resultado = "PENDENTE";

    @DocumentReference
    private OpcaoAposta opcao;
}
