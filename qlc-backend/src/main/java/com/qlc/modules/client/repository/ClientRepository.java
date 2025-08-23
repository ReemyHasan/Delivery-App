package com.qlc.modules.client.repository;

import com.qlc.modules.client.model.Client;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByPhoneNumberAndDeletedAtIsNullAndIdNot(String phoneNumber, Long clientId);

    Optional<Client> findByPhoneNumberAndDeletedAtIsNull(String phoneNumber);

    Optional<Client> findByIdAndDeletedAtIsNull(Long Id);

    boolean existsByDeviceFingerprintAndDeletedAtIsNull(String deviceId);

}