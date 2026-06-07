package com.example.b2.init;

import com.example.b2.entity.Account;
import com.example.b2.entity.Artwork;
import com.example.b2.entity.Role;
import com.example.b2.repository.AccountRepository;
import com.example.b2.repository.ArtworkRepository;
import com.example.b2.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final ArtworkRepository artworkRepository;

    @Override
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            Role adminRole = roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build());
            Role artistRole = roleRepository.save(Role.builder().roleName("ROLE_ARTIST").build());

            Account admin = accountRepository.save(Account.builder()
                    .username("boss_admin").password("123456").isActive(true).roles(Set.of(adminRole)).build());

            Account picasso = accountRepository.save(Account.builder()
                    .username("picasso").password("123456").isActive(true).roles(Set.of(artistRole)).build());

            Account vangogh = accountRepository.save(Account.builder()
                    .username("vangogh").password("123456").isActive(true).roles(Set.of(artistRole)).build());

            artworkRepository.save(Artwork.builder().title("Buc tranh 1").description("Public").isPublished(true).owner(picasso).build());
            artworkRepository.save(Artwork.builder().title("Buc tranh 2").description("Private cua Picasso").isPublished(false).owner(picasso).build());
            artworkRepository.save(Artwork.builder().title("Buc tranh 3").description("Private cua Van Gogh").isPublished(false).owner(vangogh).build());
        }
    }
}