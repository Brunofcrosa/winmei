package br.csi.winmei.service.erro;

public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException() {
        super("Credenciais inv�lidas");
    }
}
