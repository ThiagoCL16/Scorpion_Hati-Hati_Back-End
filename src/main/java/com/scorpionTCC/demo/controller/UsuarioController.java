package com.scorpionTCC.demo.controller;

import com.scorpionTCC.demo.entity.Contratante;
import com.scorpionTCC.demo.entity.Usuario;
import com.scorpionTCC.demo.responses.LoginResponse;
import com.scorpionTCC.demo.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin("*")
public class UsuarioController {
    @Autowired
    UsuarioService usuarioService;

    @PostMapping("/entrar")
    public ResponseEntity<LoginResponse> entrarNaConta(@RequestBody Map<String, Object> campos)
    {
        LoginResponse loginResponse = usuarioService.logIn(campos);
        if(loginResponse.msg().equals("Campo vazio"))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(loginResponse);
        else if (loginResponse.msg().equals("Senha correta"))
            return ResponseEntity.ok(loginResponse);
        else if (loginResponse.msg().equals("Senha incorreta"))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(loginResponse);
        else
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(loginResponse);

    }
}
