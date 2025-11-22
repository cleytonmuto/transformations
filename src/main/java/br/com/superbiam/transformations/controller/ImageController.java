package br.com.superbiam.transformations.controller;

import br.com.superbiam.transformations.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
public class ImageController {

    @Autowired
    private ImageService imageService;

    @GetMapping("/")
    public String index(Model model) {
        return "index";
    }

    @PostMapping("/decompose")
    public ResponseEntity<byte[]> decomposeImage(
            @RequestParam("image") MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (imageFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = imageFile.getContentType();
            if (contentType == null || 
                (!contentType.equals("image/jpeg") && 
                 !contentType.equals("image/png") && 
                 !contentType.equals("image/bmp") && 
                 !contentType.equals("image/gif"))) {
                return ResponseEntity.badRequest().build();
            }

            // Decompose the image
            byte[] zipData = imageService.decomposeImage(imageFile);

            // Return ZIP file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "rgb_channels.zip");
            headers.setContentLength(zipData.length);

            return new ResponseEntity<>(zipData, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/reconstruct")
    public ResponseEntity<byte[]> reconstructImage(
            @RequestParam("zipFile") MultipartFile zipFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (zipFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = zipFile.getContentType();
            if (contentType == null || !contentType.equals("application/zip") && 
                !contentType.equals("application/x-zip-compressed")) {
                // Also check filename extension as fallback
                String filename = zipFile.getOriginalFilename();
                if (filename == null || !filename.toLowerCase().endsWith(".zip")) {
                    return ResponseEntity.badRequest().build();
                }
            }

            // Reconstruct the image
            byte[] imageData = imageService.reconstructImage(zipFile);

            // Return reconstructed image
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment", "reconstructed_image.png");
            headers.setContentLength(imageData.length);

            return new ResponseEntity<>(imageData, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/invert")
    public ResponseEntity<byte[]> invertColors(
            @RequestParam("image") MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (imageFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = imageFile.getContentType();
            if (contentType == null || 
                (!contentType.equals("image/jpeg") && 
                 !contentType.equals("image/png") && 
                 !contentType.equals("image/bmp") && 
                 !contentType.equals("image/gif"))) {
                return ResponseEntity.badRequest().build();
            }

            // Invert the image colors
            byte[] imageData = imageService.invertColors(imageFile);

            // Return inverted image
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment", "inverted_image.png");
            headers.setContentLength(imageData.length);

            return new ResponseEntity<>(imageData, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/xor-encrypt")
    public ResponseEntity<byte[]> xorEncrypt(
            @RequestParam("image") MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (imageFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = imageFile.getContentType();
            if (contentType == null || 
                (!contentType.equals("image/jpeg") && 
                 !contentType.equals("image/png") && 
                 !contentType.equals("image/bmp") && 
                 !contentType.equals("image/gif"))) {
                return ResponseEntity.badRequest().build();
            }

            // Generate random image and XOR with original
            byte[] zipData = imageService.generateRandomAndXor(imageFile);

            // Return ZIP file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "xor_encrypted.zip");
            headers.setContentLength(zipData.length);

            return new ResponseEntity<>(zipData, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/xor-decrypt")
    public ResponseEntity<byte[]> xorDecrypt(
            @RequestParam("zipFile") MultipartFile zipFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (zipFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = zipFile.getContentType();
            if (contentType == null || !contentType.equals("application/zip") && 
                !contentType.equals("application/x-zip-compressed")) {
                // Also check filename extension as fallback
                String filename = zipFile.getOriginalFilename();
                if (filename == null || !filename.toLowerCase().endsWith(".zip")) {
                    return ResponseEntity.badRequest().build();
                }
            }

            // Reconstruct the original image from XORed images
            byte[] imageData = imageService.reconstructFromXor(zipFile);

            // Return reconstructed image
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment", "reconstructed_from_xor.png");
            headers.setContentLength(imageData.length);

            return new ResponseEntity<>(imageData, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/chacha20-encrypt")
    public ResponseEntity<byte[]> chacha20Encrypt(
            @RequestParam("image") MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (imageFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = imageFile.getContentType();
            if (contentType == null || 
                (!contentType.equals("image/jpeg") && 
                 !contentType.equals("image/png") && 
                 !contentType.equals("image/bmp") && 
                 !contentType.equals("image/gif"))) {
                return ResponseEntity.badRequest().build();
            }

            // Encrypt the image using ChaCha20
            byte[] zipData = imageService.encryptWithChaCha20(imageFile);

            // Return ZIP file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "chacha20_encrypted.zip");
            headers.setContentLength(zipData.length);

            return new ResponseEntity<>(zipData, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/chacha20-decrypt")
    public ResponseEntity<byte[]> chacha20Decrypt(
            @RequestParam("zipFile") MultipartFile zipFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (zipFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = zipFile.getContentType();
            if (contentType == null || !contentType.equals("application/zip") && 
                !contentType.equals("application/x-zip-compressed")) {
                // Also check filename extension as fallback
                String filename = zipFile.getOriginalFilename();
                if (filename == null || !filename.toLowerCase().endsWith(".zip")) {
                    return ResponseEntity.badRequest().build();
                }
            }

            // Decrypt the image from ChaCha20 encrypted ZIP
            byte[] imageData = imageService.decryptWithChaCha20(zipFile);

            // Return decrypted image
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment", "chacha20_decrypted.png");
            headers.setContentLength(imageData.length);

            return new ResponseEntity<>(imageData, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/dft-decompose")
    public ResponseEntity<byte[]> dftDecompose(
            @RequestParam("image") MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (imageFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = imageFile.getContentType();
            if (contentType == null || 
                (!contentType.equals("image/jpeg") && 
                 !contentType.equals("image/png") && 
                 !contentType.equals("image/bmp") && 
                 !contentType.equals("image/gif"))) {
                return ResponseEntity.badRequest().build();
            }

            // Decompose the image using DFT
            byte[] zipData = imageService.decomposeWithDFT(imageFile);

            // Return ZIP file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "dft_decomposition.zip");
            headers.setContentLength(zipData.length);

            return new ResponseEntity<>(zipData, headers, HttpStatus.OK);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/dft-reconstruct")
    public ResponseEntity<byte[]> dftReconstruct(
            @RequestParam("zipFile") MultipartFile zipFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (zipFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = zipFile.getContentType();
            if (contentType == null || !contentType.equals("application/zip") && 
                !contentType.equals("application/x-zip-compressed")) {
                // Also check filename extension as fallback
                String filename = zipFile.getOriginalFilename();
                if (filename == null || !filename.toLowerCase().endsWith(".zip")) {
                    return ResponseEntity.badRequest().build();
                }
            }

            // Reconstruct the image from DFT decomposition
            byte[] imageData = imageService.reconstructFromDFT(zipFile);

            // Return reconstructed image
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment", "dft_reconstructed.png");
            headers.setContentLength(imageData.length);

            return new ResponseEntity<>(imageData, headers, HttpStatus.OK);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/apply-filters")
    public ResponseEntity<byte[]> applyFilters(
            @RequestParam("image") MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (imageFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validate file type
            String contentType = imageFile.getContentType();
            if (contentType == null || 
                (!contentType.equals("image/jpeg") && 
                 !contentType.equals("image/png") && 
                 !contentType.equals("image/bmp") && 
                 !contentType.equals("image/gif"))) {
                return ResponseEntity.badRequest().build();
            }

            // Apply filters to the image
            byte[] zipData = imageService.applyFilters(imageFile);

            // Return ZIP file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "filtered_images.zip");
            headers.setContentLength(zipData.length);

            return new ResponseEntity<>(zipData, headers, HttpStatus.OK);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

