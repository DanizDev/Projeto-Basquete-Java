package school.sptech;

import school.sptech.exception.CandidatoInvalidoException;

import java.time.LocalDate;


public class Candidato {

    private String nome;
    private String documento;
    private String email;
    private LocalDate dataNascimento;

    public Candidato() {
    }

    public Candidato(String nome, String documento, String email, LocalDate dataNascimento) {
        setNome(nome);
        setDocumento(documento);
        setEmail(email);
        setDataNascimento(dataNascimento);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new CandidatoInvalidoException("O nome do candidato não pode ser nulo ou vazio.");
        }
        this.nome = nome.trim();
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new CandidatoInvalidoException("O documento do candidato não pode ser nulo ou vazio.");
        }
        this.documento = documento.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new CandidatoInvalidoException("O e-mail do candidato é inválido (deve conter '@').");
        }
        this.email = email.trim();
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) {
            throw new CandidatoInvalidoException("A data de nascimento não pode ser nula ou futura.");
        }
        this.dataNascimento = dataNascimento;
    }

    @Override
    public String toString() {
        return String.format("Candidato{nome='%s', documento='%s', email='%s', dataNascimento=%s}",
                nome, documento, email, dataNascimento);
    }
}
