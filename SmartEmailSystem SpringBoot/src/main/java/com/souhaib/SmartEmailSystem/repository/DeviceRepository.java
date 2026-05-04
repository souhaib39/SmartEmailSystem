package com.souhaib.SmartEmailSystem.repository;

import com.souhaib.SmartEmailSystem.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    List<Device> findByUserIdAndIsActiveTrue(Long userId);

    Optional<Device> findByFcmToken(String fcmToken);

    void deleteByFcmToken(String fcmToken);

}