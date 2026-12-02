package com.example.tutapp.controller;

import com.example.tutapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.example.tutapp.DTO.userDTO;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<userDTO.ResponseUser> create(@Valid @RequestBody userDTO.CreateUser user) {
        userDTO.ResponseUser response = userService.createUser(user);
        return new  ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<userDTO.ResponseUser>> getAllUser() {
        List<userDTO.ResponseUser> users = userService.GetAllUser();
        return ResponseEntity.ok(users);
    }

    @GetMapping
    public ResponseEntity<?> getUserById(@RequestParam("id") String id, Authentication auth) {
        //L'email n'est visible que par l'admin et le propriétaire du compte
        if (id.equals(auth.getName()) || estAdmin(auth)) {
            return ResponseEntity.ok(userService.getUserById(id));
        }
        return ResponseEntity.ok(userService.getPublicUserById(id));
    }

    @GetMapping("/me")
    public ResponseEntity<userDTO.ResponseUser> getMe(Authentication auth) {
        return ResponseEntity.ok(userService.getUserById(auth.getName()));
    }
    
    

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable("id") String id, @Valid @RequestBody userDTO.UpdateUser updateUser, Authentication auth){
        verifierProprietaire(id, auth);
        return ResponseEntity.ok(userService.updateUser(id, updateUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable("id") String id, Authentication auth) {
        verifierProprietaire(id, auth);
        boolean estSupprime = userService.DeleteUser(id);

        if(!estSupprime){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Suppression impossible: Utilisateur non trouvé");
        }

        return ResponseEntity.ok("Utilisateur supprimé avec succès");
    }

    private boolean estAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    //Un utilisateur ne peut modifier ou supprimer que son propre compte
    private void verifierProprietaire(String id, Authentication auth) {
        if (!id.equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez agir que sur votre propre compte");
        }
    }
}
