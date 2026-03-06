package com.amogh.filevault;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

    FileEntity findBySecretKey(String secretKey);

}