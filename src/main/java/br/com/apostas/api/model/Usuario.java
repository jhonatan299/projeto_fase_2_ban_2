package br.com.apostas.api.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    private Integer codusuario;

    @NotBlank(message = "O nome e obrigatorio")
    @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
    private String nome;

    @NotBlank(message = "O email e obrigatorio")
    @Email(message = "Email invalido")
    private String email;

    private String senha;

    @Builder.Default
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @Builder.Default
    private String status = "ATIVO";

    public boolean isAtivo() {
        return "ATIVO".equalsIgnoreCase(this.status);
    }
}
