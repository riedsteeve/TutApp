package com.example.tutapp.DTO;

import com.example.tutapp.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class userDTO {

    public record CreateUser(
            @NotBlank @Size(max = 255) String nom,
            @NotBlank @Size(max = 255) String prenom,
            @NotBlank @Size(max = 255) String username,
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(min = 8, max = 72) String mdp) {

    }

    //Le mdp est optionnel : s'il est vide, l'ancien est conservé
    public record UpdateUser(
            @NotBlank @Size(max = 255) String nom,
            @NotBlank @Size(max = 255) String prenom,
            @NotBlank @Size(max = 255) String username,
            @NotBlank @Email @Size(max = 255) String email,
            @Pattern(regexp = "(?s)\\s*|.{8,72}", message = "doit contenir entre 8 et 72 caractères") String mdp) {

    }

    public record ResponseUser(String id, String nom, String prenom, String username, String email, Role role) {

    }

    //Ce que les autres utilisateurs peuvent voir
    public record PublicUser(String id, String username) {

    }

}
