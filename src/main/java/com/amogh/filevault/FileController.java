package com.amogh.filevault;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

@RestController
@RequestMapping("/files")
public class FileController {

    private final String UPLOAD_DIR = "C:/filevault/uploads/";

    @Autowired
    private FileRepository repository;

    // ✅ UPLOAD API
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) throws IOException {

        File folder = new File(UPLOAD_DIR);
        if (!folder.exists()) folder.mkdirs();

        File dest = new File(UPLOAD_DIR + file.getOriginalFilename());
        file.transferTo(dest);

        FileEntity entity = new FileEntity();
        entity.setFileName(file.getOriginalFilename());
        entity.setFileType(file.getContentType());
        entity.setFilePath(dest.getAbsolutePath());

        String key = UUID.randomUUID().toString();
        entity.setSecretKey(key);

        repository.save(entity);

        return "✅ File uploaded. Your secret key: " + key;
    }

    // ✅ DOWNLOAD API
    @GetMapping("/download/{key}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String key) throws Exception {

        FileEntity file = repository.findBySecretKey(key);

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        Path path = new File(file.getFilePath()).toPath();
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getFileName() + "\"")
                .body(resource);
    }
}