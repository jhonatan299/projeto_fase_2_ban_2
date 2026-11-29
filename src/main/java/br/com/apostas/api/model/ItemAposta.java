package br.com.apostas.api.model;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

/**
 * Subdocumento embutido no bilhete ('aposta.itens') que registra o palpite e congela a odd.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemAposta {

    // Identificador do item (sequência 'item_aposta' da coleção 'contadores')
    private Integer coditem;

    @Field(targetType = FieldType.DECIMAL128)
    // Cotação contratada congelada na emissão
    private BigDecimal oddcadastrada;

    @Builder.Default
    private String resultado = "PENDENTE";

    @DocumentReference
    // Referência à opção escolhida (armazena apenas o _id)
    private OpcaoAposta opcao;
}
