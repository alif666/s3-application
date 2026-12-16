package com.aws.fileUpload.S3Application.controller;

import com.aws.fileUpload.S3Application.service.S3Service;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/s3")
public class S3Controller {

    private final S3Service service;

    public S3Controller(S3Service service) {
        this.service = service;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponse uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        validateFilename(file.getOriginalFilename());
        return new UploadResponse(service.uploadFile(file));
    }

    public record UploadResponse(String url) {}

    @GetMapping("/url")
    public UrlResponse getFileUrl(@RequestParam("filename") String filename) {
        validateFilename(filename);
        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .pathSegment("api", "s3", "file", filename)
                .build()
                .encode()
                .toUriString();
        return new UrlResponse(url);
    }

    public record UrlResponse(String url) {}

    @GetMapping("/file/{filename:.+}")
    public void viewFile(@PathVariable String filename,
                         HttpServletResponse response) throws IOException {
        validateFilename(filename);
        try (var input = service.downloadFile(filename)) {
            String contentType = input.response().contentType();
            response.setContentType(StringUtils.hasText(contentType)
                    ? contentType
                    : MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.inline()
                            .filename(filename, StandardCharsets.UTF_8)
                            .build()
                            .toString());
            input.transferTo(response.getOutputStream());
        } catch (NoSuchKeyException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found", e);
        }
    }

    @GetMapping("/download")
    public void downloadFile(@RequestParam("filename") String filename,
                             HttpServletResponse response) throws IOException {
        validateFilename(filename);
        try (var input = service.downloadFile(filename)) {
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                    .filename(filename, StandardCharsets.UTF_8).build().toString());
            input.transferTo(response.getOutputStream());
        } catch (NoSuchKeyException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found", e);
        }
    }

    private static void validateFilename(String filename) {
        if (!StringUtils.hasText(filename) || filename.contains("/") || filename.contains("\\")
                || filename.chars().anyMatch(Character::isISOControl)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid filename");
        }
    }
}
