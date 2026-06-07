package com.example.b2.service;

import com.example.b2.dto.ArtworkDTO;
import com.example.b2.entity.Account;
import com.example.b2.entity.Artwork;
import com.example.b2.repository.AccountRepository;
import com.example.b2.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    public List<ArtworkDTO> getArtworksByRole() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Account currentUser = accountRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Khong tim thay Account"));

        List<String> roles = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        List<Artwork> allArtworks = artworkRepository.findAll();

        return allArtworks.stream()
                .filter(artwork -> {
                    if (roles.contains("ROLE_ADMIN")) {
                        return true;
                    }
                    if (roles.contains("ROLE_ARTIST")) {
                        return artwork.isPublished() || artwork.getOwner().getId().equals(currentUser.getId());
                    }
                    return false;
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ArtworkDTO convertToDTO(Artwork artwork) {
        return ArtworkDTO.builder()
                .id(artwork.getId())
                .title(artwork.getTitle())
                .description(artwork.getDescription())
                .isPublished(artwork.isPublished())
                .ownerName(artwork.getOwner().getUsername())
                .build();
    }
}