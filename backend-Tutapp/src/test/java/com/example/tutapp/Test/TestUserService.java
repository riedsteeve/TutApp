package com.example.tutapp.Test;

import com.example.tutapp.DTO.userDTO;
import com.example.tutapp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
public class TestUserService {

    @Autowired
    private UserService userService;

    @Test
    public void creerUtilisateur() {
        // On crée un utilisateur
        userDTO.ResponseUser cree = userService.createUser(new userDTO.CreateUser(
                "LE TEST", "Steeve", "RiedSteeve", "integration@example.com", "motdepasse"));

        // On le recherche dans la base avec son id
        userDTO.ResponseUser trouve = userService.getUserById(cree.id());

        assertEquals("RiedSteeve", trouve.username());
        assertEquals("integration@example.com", trouve.email());


    }
}
