package com.fran.proyectomodulo4.tiendalunasol.login.usuario.controller;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.RegistroUsuarioDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/register_admin")
    public ResponseEntity<?> responseEntityRegister(@Valid @RequestBody RegistroUsuarioDTO registroUsuarioDTO){
        Usuario saveUser = userService.saveNewUser(registroUsuarioDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body("Usuario creado con exito. ID asignado: " + saveUser.getIdCajero());
    }

    @GetMapping("/get_users")
    public ResponseEntity<?> responseEntityRead(@PageableDefault(size = 100, sort = "idCajero") Pageable pageable){
        return ResponseEntity.status(HttpStatus.OK).body(userService.getUsers(pageable));
    }

    @PutMapping("/update_user/{id}")
    public ResponseEntity<?> responseEntityUpdate(@PathVariable Long id, @Valid @RequestBody RegistroUsuarioDTO registroUsuarioDTO){
        return ResponseEntity.status(HttpStatus.OK).body(userService.updateUserById(id, registroUsuarioDTO));
    }

    @DeleteMapping("/delete_user/{id}")
    public ResponseEntity<?> responseEntityDelete(@PathVariable Long id){
        userService.deleteUserById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Usuario con el id: " + id + " eliminado con exito");
    }
}
