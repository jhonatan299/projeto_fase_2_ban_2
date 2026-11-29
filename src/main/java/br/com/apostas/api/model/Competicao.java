package br.com.apostas.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.time.LocalDate;

/**
 * Documento de domínio mapeado para a coleção 'competicao' do MongoDB.
 */
@Document(collection = "competicao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competicao {

    @Id
    // Chave primária (_id) do torneio
    private Integer codcompeticao;

    @NotBlank(message = "O nome da competicao e obrigatorio")
    private String nome;

    private String pais;

    @NotNull(message = "A data de inicio e obrigatoria")
    private LocalDate dataInicio;

    private LocalDate dataFim;

    @NotNull(message = "O esporte e obrigatorio")
    @DocumentReference
    // Referência N:1 à modalidade esportiva (armazena apenas o _id do esporte)
    private Esporte esporte;
}
