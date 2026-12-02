package com.example.tutapp.service;

import com.example.tutapp.model.User;
import com.example.tutapp.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.example.tutapp.DTO.userDTO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public List<userDTO.ResponseUser> GetAllUser() {
        return userRepository.findByIsDeletedFalse().stream()
                .map(this::toResponse)
                .toList();
    }

    public userDTO.ResponseUser getUserById(String id){
        return toResponse(trouverUser(id));
    }

    public userDTO.PublicUser getPublicUserById(String id){
        User user = trouverUser(id);
        return new userDTO.PublicUser(user.getId(), user.getUsername());
    }

    public userDTO.ResponseUser createUser(userDTO.CreateUser createUser) {
        String email = normaliserEmail(createUser.email());
        verifierEmailLibre(email);

        User utilisateur = new User();
        utilisateur.setNom(createUser.nom());
        utilisateur.setPrenom(createUser.prenom());
        utilisateur.setEmail(email);
        utilisateur.setMdp(hasherMdp(createUser.mdp()));
        utilisateur.setUsername(createUser.username());
        utilisateur.setCreated_At(OffsetDateTime.now());

        return toResponse(enregistrer(utilisateur));
    }

    public userDTO.ResponseUser updateUser (String id, userDTO.UpdateUser updateUser){
        //on vérifie l'existence du user
        User existingUser = trouverUser(id);

        String email = normaliserEmail(updateUser.email());
        if (!email.equals(existingUser.getEmail())) {
            verifierEmailLibre(email);
        }

        existingUser.setNom(updateUser.nom());
        existingUser.setPrenom(updateUser.prenom());
        existingUser.setEmail(email);
        existingUser.setUsername(updateUser.username());

        //On vérifie que le user mette bien quelque chose dedans
        if (updateUser.mdp() != null && !updateUser.mdp().isBlank()) {
            existingUser.setMdp(hasherMdp(updateUser.mdp()));
        }
        existingUser.setUpdated_At(OffsetDateTime.now());

        return toResponse(enregistrer(existingUser));
    }

    public boolean DeleteUser(String id) {
        //On vérifie si le User existe d'abord
        var ExisteUser = userRepository.findByIdAndIsDeletedFalse(id);

        if(ExisteUser.isEmpty()) {
            return false;
        }

        User utilisateur = ExisteUser.get();
        utilisateur.setDeleted(true);
        utilisateur.setUpdated_At(OffsetDateTime.now());
        userRepository.save(utilisateur);

        return true;
    }

    private User trouverUser(String id) {
        return userRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé !"));
    }

    private void verifierEmailLibre(String email) {
        if (userRepository.existsByEmail(email)) {
            throw emailDejaUtilise();
        }
    }

    private User enregistrer(User utilisateur) {
        try {
            return userRepository.save(utilisateur);
        } catch (DataIntegrityViolationException ex) {
            //Deux requêtes simultanées avec le même email : la base refuse la seconde
            throw emailDejaUtilise();
        }
    }

    private ResponseStatusException emailDejaUtilise() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Cet email est déjà utilisé");
    }

    private String hasherMdp(String mdp) {
        //Bcrypt accepte 72 octets maximum (un caractère accentué en compte plusieurs)
        if (mdp.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe est trop long");
        }
        return passwordEncoder.encode(mdp);
    }

    private userDTO.ResponseUser toResponse(User user) {
        return new userDTO.ResponseUser(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }
}
