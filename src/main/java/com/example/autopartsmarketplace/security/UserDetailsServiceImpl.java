package com.example.autopartsmarketplace.security;
import com.example.autopartsmarketplace.constants.ErrorMessages;
import com.example.autopartsmarketplace.exception.ResourceNotFoundException;
import com.example.autopartsmarketplace.user.entity.UserEntity;
import com.example.autopartsmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {
        return userRepository
                .findByEmailIgnoreCaseAndDeletedFalse(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                ErrorMessages.userNotFound
                        )
                );
    }
}
