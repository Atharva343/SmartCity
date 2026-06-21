package com.smartcity.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

@Service
public class CloudinaryService {

    @Autowired
    private Cloudinary cloudinary;

    public Map uploadImage(MultipartFile file) throws IOException {
        Map params = ObjectUtils.asMap(
                "folder", "smartcity3-complaints",
                "allowed_formats", Arrays.asList("jpg", "jpeg", "png", "webp"),
                "transformation", new Transformation().width(1200).height(900).crop("limit").quality("auto:good")
        );
        return cloudinary.uploader().upload(file.getBytes(), params);
    }

    public void deleteImage(String publicId) throws IOException {
        if (publicId != null && !publicId.trim().isEmpty()) {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        }
    }
}
