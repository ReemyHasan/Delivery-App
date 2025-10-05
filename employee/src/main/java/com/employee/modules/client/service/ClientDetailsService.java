package com.employee.modules.client.service;


import com.employee.modules.client.model.Client;
import com.employee.modules.client.repository.ClientRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class ClientDetailsService implements UserDetailsService {

    private final ClientRepository clientRepository;

    public ClientDetailsService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;

    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));
    }


    public Client findByPhoneNumber(String phoneNumber) {
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(phoneNumber)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));

    }

    public Client findByPhoneNumberAcceptNull(String phoneNumber) {
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(phoneNumber)
                .orElse(null);

    }
    public Client findByID(Long id) {
        return clientRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));

    }

    public void save(Client user) {
         clientRepository.save(user);
    }


}