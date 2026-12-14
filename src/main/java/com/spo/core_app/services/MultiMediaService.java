package com.spo.core_app.services;

import com.spo.core_app.responses.FileUploadResultDto;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface MultiMediaService {

    public void getImage();
    public FileUploadResultDto uploadImage(MultipartFile file, String path, String fileName);
    public void deleteImage();
}
