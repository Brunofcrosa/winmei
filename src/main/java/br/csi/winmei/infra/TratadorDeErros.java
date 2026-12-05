package br.csi.winmei.infra;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import br.csi.winmei.service.erro.RecursoNaoEncontradoException;
import br.csi.winmei.service.erro.DadosInvalidosException;
import br.csi.winmei.service.erro.ConflitoException;
import br.csi.winmei.service.erro.CredenciaisInvalidasException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ProblemDetail> tratarNaoEncontrado(RecursoNaoEncontradoException exception, HttpServletRequest request) {
        return tratarErro(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ProblemDetail> tratarDados(DadosInvalidosException exception, HttpServletRequest request) {
        return tratarErro(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ProblemDetail> tratarConflitoDeNegocio(ConflitoException exception, HttpServletRequest request) {
        return tratarErro(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ProblemDetail> tratarCredenciais(CredenciaisInvalidasException exception, HttpServletRequest request) {
        return tratarErro(HttpStatus.UNAUTHORIZED, exception.getMessage(), request);
    }

    private ResponseEntity<ProblemDetail> tratarErro(HttpStatus status, String mensagem, HttpServletRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, mensagem);
        problema.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(status).body(problema);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> tratarValidacao(MethodArgumentNotValidException exception, HttpServletRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dados inv�lidos");
        problema.setInstance(URI.create(request.getRequestURI()));
        Map<String, String> campos = new TreeMap<>();
        exception.getBindingResult().getFieldErrors().forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        problema.setProperty("campos", campos);
        return ResponseEntity.badRequest().body(problema);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> tratarCorpoInvalido(HttpServletRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Corpo da requisi��o inv�lido");
        problema.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.badRequest().body(problema);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> tratarConflito(HttpServletRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Opera��o viola uma restri��o dos dados");
        problema.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problema);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tratarParametroInvalido(MethodArgumentTypeMismatchException exception,
                                                                 HttpServletRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Par�metro inv�lido: " + exception.getName());
        problema.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.badRequest().body(problema);
    }
}
