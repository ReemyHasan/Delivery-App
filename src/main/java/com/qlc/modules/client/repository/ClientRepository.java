package com.qlc.modules.client.repository;

import com.qlc.modules.client.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
//    Optional<Client> findByPhoneNumber(String phoneNumber);

    Optional<Client> findByNationalId(String nationalId);
    Optional<Client> findByDeviceFingerprint(String deviceId);

//    boolean existsByDeviceFingerprint(String deviceId);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long clientId);

    boolean existsByPhoneNumberAndDeletedAtIsNull(String phoneNumber);

    boolean existsByPhoneNumberAndDeletedAtIsNullAndIdNot(String phoneNumber, Long clientId);


    Optional<Client> findByPhoneNumberAndDeletedAtIsNull(String phoneNumber);

    Optional<Client> findByNationalIdAndDeletedAtIsNull(String nationalId);

    Optional<Client> findByDeviceFingerprintAndDeletedAtIsNull(String deviceId);

    boolean existsByDeviceFingerprintAndDeletedAtIsNull(String deviceId);

}