package com.qlc.modules.client.service;

import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static com.qlc.modules.shared.utils.PublicFunctions.getMessage;

@Service
@RequiredArgsConstructor
public class ClientDetailsService implements UserDetailsService {

    private final ClientRepository clientRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return clientRepository.findByPhoneNumber(username)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));
    }


    public Client findByPhoneNumber(String phoneNumber) {
        return clientRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));

    }

    public void save(Client user) {
         clientRepository.save(user);
    }
}