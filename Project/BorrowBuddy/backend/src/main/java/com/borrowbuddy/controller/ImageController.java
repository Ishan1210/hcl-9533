package com.borrowbuddy.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/images")
public class ImageController {

    private final Path directory;

    public ImageController(@Value("${app.upload.directory:uploads}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> upload(
            @RequestParam("file") MultipartFile file) throws IOException {

        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Choose an image up to 5 MB."
            );
        }

        BufferedImage image;
        String format;

        try (InputStream input = file.getInputStream();
             ImageInputStream stream = ImageIO.createImageInputStream(input)) {

            if (stream == null) {
                throw invalid();
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);

            if (!readers.hasNext()) {
                throw invalid();
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(stream, true, true);

                format = reader.getFormatName().toLowerCase(Locale.ROOT);

                if (!format.equals("jpeg") && !format.equals("png")) {
                    throw invalid();
                }

                if ((long) reader.getWidth(0) * reader.getHeight(0) > 16000000L) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Image exceeds 16 megapixels."
                    );
                }

                image = reader.read(0);

            } finally {
                reader.dispose();
            }

        } catch (IOException e) {
            throw invalid();
        }

        if (image == null) {
            throw invalid();
        }

        String name = UUID.randomUUID()
                + (format.equals("jpeg") ? ".jpg" : ".png");

        Files.createDirectories(directory);

        Path destination = directory.resolve(name);

        try (OutputStream out = Files.newOutputStream(
                destination, StandardOpenOption.CREATE_NEW)) {

            if (!ImageIO.write(image, format, out)) {
                throw new IOException("Image encoding failed");
            }

        } catch (IOException e) {
            Files.deleteIfExists(destination);
            throw e;
        }

        return Map.of("imageUrl", "/api/v1/images/" + name);
    }

    @GetMapping("/{name}")
    public ResponseEntity<byte[]> read(
            @PathVariable String name) throws IOException {

        if (!name.matches("[0-9a-f-]{36}\\.(jpg|png)")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Path path = directory.resolve(name);

        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok()
                .contentType(name.endsWith(".png")
                        ? MediaType.IMAGE_PNG
                        : MediaType.IMAGE_JPEG)
                .header("X-Content-Type-Options", "nosniff")
                .body(Files.readAllBytes(path));
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Choose a valid JPG or PNG image."
        );
    }
}