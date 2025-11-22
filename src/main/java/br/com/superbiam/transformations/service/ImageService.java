package br.com.superbiam.transformations.service;

import org.jtransforms.fft.DoubleFFT_2D;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Cipher;
import javax.crypto.spec.ChaCha20ParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Random;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Service
public class ImageService {

    /**
     * Decomposes an image into 3 separate RGB channel images
     * @param imageFile The original image file
     * @return ZIP file containing the 3 channel images
     * @throws IOException if image processing fails
     */
    public byte[] decomposeImage(MultipartFile imageFile) throws IOException {
        // Read the original image
        BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
        if (originalImage == null) {
            throw new IOException("Unable to read image file. Supported formats: JPG, PNG, BMP, GIF");
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Create three separate images for each RGB channel
        BufferedImage redChannel = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage greenChannel = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage blueChannel = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Extract each channel
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                
                // Extract individual channels
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                // Create grayscale images for each channel
                int redRGB = (red << 16) | (red << 8) | red;
                int greenRGB = (green << 16) | (green << 8) | green;
                int blueRGB = (blue << 16) | (blue << 8) | blue;

                redChannel.setRGB(x, y, redRGB);
                greenChannel.setRGB(x, y, greenRGB);
                blueChannel.setRGB(x, y, blueRGB);
            }
        }

        // Create ZIP file with the three channel images
        ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(zipOutputStream)) {
            // Add red channel
            addImageToZip(zip, redChannel, "red_channel.png");
            
            // Add green channel
            addImageToZip(zip, greenChannel, "green_channel.png");
            
            // Add blue channel
            addImageToZip(zip, blueChannel, "blue_channel.png");
        }

        return zipOutputStream.toByteArray();
    }

    /**
     * Reconstructs an image from 3 RGB channel images in a ZIP file
     * @param zipFile The ZIP file containing the 3 channel images
     * @return The reconstructed image as PNG bytes
     * @throws IOException if image processing fails
     */
    public byte[] reconstructImage(MultipartFile zipFile) throws IOException {
        BufferedImage redChannel = null;
        BufferedImage greenChannel = null;
        BufferedImage blueChannel = null;

        // Extract images from ZIP
        try (ZipInputStream zipInputStream = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                String entryName = entry.getName().toLowerCase();
                BufferedImage channelImage = ImageIO.read(zipInputStream);
                
                if (channelImage != null) {
                    if (entryName.contains("red")) {
                        redChannel = channelImage;
                    } else if (entryName.contains("green")) {
                        greenChannel = channelImage;
                    } else if (entryName.contains("blue")) {
                        blueChannel = channelImage;
                    }
                }
                zipInputStream.closeEntry();
            }
        }

        // Validate that all three channels were found
        if (redChannel == null || greenChannel == null || blueChannel == null) {
            throw new IOException("ZIP file must contain three images named with 'red', 'green', and 'blue' in their filenames");
        }

        // Validate dimensions
        int width = redChannel.getWidth();
        int height = redChannel.getHeight();
        
        if (greenChannel.getWidth() != width || greenChannel.getHeight() != height ||
            blueChannel.getWidth() != width || blueChannel.getHeight() != height) {
            throw new IOException("All three channel images must have the same dimensions");
        }

        // Reconstruct the original image
        BufferedImage reconstructed = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Get RGB values from each channel (they're grayscale, so we take the red component)
                int redRGB = redChannel.getRGB(x, y);
                int greenRGB = greenChannel.getRGB(x, y);
                int blueRGB = blueChannel.getRGB(x, y);

                // Extract the intensity from each channel
                int red = (redRGB >> 16) & 0xFF;
                int green = (greenRGB >> 16) & 0xFF;
                int blue = (blueRGB >> 16) & 0xFF;

                // Combine channels
                int rgb = (red << 16) | (green << 8) | blue;
                reconstructed.setRGB(x, y, rgb);
            }
        }

        // Convert to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(reconstructed, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Inverts the colors of an image (creates a negative effect)
     * @param imageFile The original image file
     * @return The inverted image as PNG bytes
     * @throws IOException if image processing fails
     */
    public byte[] invertColors(MultipartFile imageFile) throws IOException {
        // Read the original image
        BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
        if (originalImage == null) {
            throw new IOException("Unable to read image file. Supported formats: JPG, PNG, BMP, GIF");
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Create inverted image
        BufferedImage invertedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Invert each pixel
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                
                // Extract individual channels
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                // Invert each channel (255 - value)
                int invertedRed = 255 - red;
                int invertedGreen = 255 - green;
                int invertedBlue = 255 - blue;

                // Combine inverted channels
                int invertedRGB = (invertedRed << 16) | (invertedGreen << 8) | invertedBlue;
                invertedImage.setRGB(x, y, invertedRGB);
            }
        }

        // Convert to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(invertedImage, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Generates a random image and XORs it with the original image
     * @param imageFile The original image file
     * @return ZIP file containing the random image and the XORed image
     * @throws IOException if image processing fails
     */
    public byte[] generateRandomAndXor(MultipartFile imageFile) throws IOException {
        // Read the original image
        BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
        if (originalImage == null) {
            throw new IOException("Unable to read image file. Supported formats: JPG, PNG, BMP, GIF");
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Create random image with same dimensions
        BufferedImage randomImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage xorImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        Random random = new Random();

        // Generate random pixels and XOR with original
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Get original pixel
                int originalRGB = originalImage.getRGB(x, y);
                int originalRed = (originalRGB >> 16) & 0xFF;
                int originalGreen = (originalRGB >> 8) & 0xFF;
                int originalBlue = originalRGB & 0xFF;

                // Generate random pixel
                int randomRed = random.nextInt(256);
                int randomGreen = random.nextInt(256);
                int randomBlue = random.nextInt(256);
                int randomRGB = (randomRed << 16) | (randomGreen << 8) | randomBlue;
                randomImage.setRGB(x, y, randomRGB);

                // XOR operation: original XOR random
                int xorRed = originalRed ^ randomRed;
                int xorGreen = originalGreen ^ randomGreen;
                int xorBlue = originalBlue ^ randomBlue;
                int xorRGB = (xorRed << 16) | (xorGreen << 8) | xorBlue;
                xorImage.setRGB(x, y, xorRGB);
            }
        }

        // Create ZIP file with both images
        ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(zipOutputStream)) {
            // Add random image
            addImageToZip(zip, randomImage, "random_image.png");
            
            // Add XORed image
            addImageToZip(zip, xorImage, "xored_image.png");
        }

        return zipOutputStream.toByteArray();
    }

    /**
     * Reconstructs the original image from the random image and XORed image
     * @param zipFile The ZIP file containing the random image and XORed image
     * @return The reconstructed original image as PNG bytes
     * @throws IOException if image processing fails
     */
    public byte[] reconstructFromXor(MultipartFile zipFile) throws IOException {
        BufferedImage randomImage = null;
        BufferedImage xorImage = null;

        // Extract images from ZIP
        try (ZipInputStream zipInputStream = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                String entryName = entry.getName().toLowerCase();
                BufferedImage image = ImageIO.read(zipInputStream);
                
                if (image != null) {
                    if (entryName.contains("random")) {
                        randomImage = image;
                    } else if (entryName.contains("xor")) {
                        xorImage = image;
                    }
                }
                zipInputStream.closeEntry();
            }
        }

        // Validate that both images were found
        if (randomImage == null || xorImage == null) {
            throw new IOException("ZIP file must contain two images: one named with 'random' and one named with 'xor' in their filenames");
        }

        // Validate dimensions
        int width = randomImage.getWidth();
        int height = randomImage.getHeight();
        
        if (xorImage.getWidth() != width || xorImage.getHeight() != height) {
            throw new IOException("Both images must have the same dimensions");
        }

        // Reconstruct the original image by XORing: (original XOR random) XOR random = original
        BufferedImage reconstructed = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Get pixels from both images
                int randomRGB = randomImage.getRGB(x, y);
                int xorRGB = xorImage.getRGB(x, y);

                // Extract channels
                int randomRed = (randomRGB >> 16) & 0xFF;
                int randomGreen = (randomRGB >> 8) & 0xFF;
                int randomBlue = randomRGB & 0xFF;

                int xorRed = (xorRGB >> 16) & 0xFF;
                int xorGreen = (xorRGB >> 8) & 0xFF;
                int xorBlue = xorRGB & 0xFF;

                // Reconstruct: XORed XOR random = original
                int originalRed = xorRed ^ randomRed;
                int originalGreen = xorGreen ^ randomGreen;
                int originalBlue = xorBlue ^ randomBlue;

                // Combine channels
                int originalRGB = (originalRed << 16) | (originalGreen << 8) | originalBlue;
                reconstructed.setRGB(x, y, originalRGB);
            }
        }

        // Convert to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(reconstructed, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Encrypts an image using ChaCha20 stream cipher
     * @param imageFile The original image file
     * @return ZIP file containing the encrypted image, key, and nonce
     * @throws IOException if image processing fails
     */
    public byte[] encryptWithChaCha20(MultipartFile imageFile) throws IOException {
        // Read the original image
        BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
        if (originalImage == null) {
            throw new IOException("Unable to read image file. Supported formats: JPG, PNG, BMP, GIF");
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Generate random 256-bit key (32 bytes) and 96-bit nonce (12 bytes)
        SecureRandom secureRandom = new SecureRandom();
        byte[] key = new byte[32];
        byte[] nonce = new byte[12];
        secureRandom.nextBytes(key);
        secureRandom.nextBytes(nonce);

        // Convert image to byte array (RGB format: width * height * 3 bytes)
        byte[] imageBytes = new byte[width * height * 3];
        int index = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                imageBytes[index++] = (byte) ((rgb >> 16) & 0xFF); // Red
                imageBytes[index++] = (byte) ((rgb >> 8) & 0xFF);  // Green
                imageBytes[index++] = (byte) (rgb & 0xFF);          // Blue
            }
        }

        // Generate ChaCha20 keystream and XOR with image bytes
        byte[] keystream = generateChaCha20Keystream(key, nonce, imageBytes.length);
        byte[] encryptedBytes = new byte[imageBytes.length];
        for (int i = 0; i < imageBytes.length; i++) {
            encryptedBytes[i] = (byte) (imageBytes[i] ^ keystream[i]);
        }

        // Convert encrypted bytes back to image
        BufferedImage encryptedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        index = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = encryptedBytes[index++] & 0xFF;
                int green = encryptedBytes[index++] & 0xFF;
                int blue = encryptedBytes[index++] & 0xFF;
                int rgb = (red << 16) | (green << 8) | blue;
                encryptedImage.setRGB(x, y, rgb);
            }
        }

        // Create ZIP file with encrypted image, key, and nonce
        ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(zipOutputStream)) {
            // Add encrypted image
            addImageToZip(zip, encryptedImage, "chacha20_encrypted.png");
            
            // Add key (Base64 encoded)
            ZipEntry keyEntry = new ZipEntry("key.txt");
            zip.putNextEntry(keyEntry);
            zip.write(Base64.getEncoder().encodeToString(key).getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            
            // Add nonce (Base64 encoded)
            ZipEntry nonceEntry = new ZipEntry("nonce.txt");
            zip.putNextEntry(nonceEntry);
            zip.write(Base64.getEncoder().encodeToString(nonce).getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }

        return zipOutputStream.toByteArray();
    }

    /**
     * Decrypts an image from ChaCha20 encrypted ZIP file
     * @param zipFile The ZIP file containing the encrypted image, key, and nonce
     * @return The decrypted original image as PNG bytes
     * @throws IOException if image processing fails
     */
    public byte[] decryptWithChaCha20(MultipartFile zipFile) throws IOException {
        BufferedImage encryptedImage = null;
        byte[] key = null;
        byte[] nonce = null;

        // Extract files from ZIP
        try (ZipInputStream zipInputStream = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                String entryName = entry.getName().toLowerCase();
                
                if (entryName.contains("encrypted") && entryName.endsWith(".png")) {
                    encryptedImage = ImageIO.read(zipInputStream);
                } else if (entryName.equals("key.txt")) {
                    ByteArrayOutputStream keyBytes = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zipInputStream.read(buffer)) > 0) {
                        keyBytes.write(buffer, 0, len);
                    }
                    key = Base64.getDecoder().decode(keyBytes.toString(StandardCharsets.UTF_8));
                } else if (entryName.equals("nonce.txt")) {
                    ByteArrayOutputStream nonceBytes = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zipInputStream.read(buffer)) > 0) {
                        nonceBytes.write(buffer, 0, len);
                    }
                    nonce = Base64.getDecoder().decode(nonceBytes.toString(StandardCharsets.UTF_8));
                }
                zipInputStream.closeEntry();
            }
        }

        // Validate that all required files were found
        if (encryptedImage == null || key == null || nonce == null) {
            throw new IOException("ZIP file must contain: encrypted image (PNG), key.txt, and nonce.txt");
        }

        if (key.length != 32 || nonce.length != 12) {
            throw new IOException("Invalid key or nonce size. Key must be 32 bytes, nonce must be 12 bytes.");
        }

        int width = encryptedImage.getWidth();
        int height = encryptedImage.getHeight();

        // Convert encrypted image to byte array
        byte[] encryptedBytes = new byte[width * height * 3];
        int index = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = encryptedImage.getRGB(x, y);
                encryptedBytes[index++] = (byte) ((rgb >> 16) & 0xFF); // Red
                encryptedBytes[index++] = (byte) ((rgb >> 8) & 0xFF);  // Green
                encryptedBytes[index++] = (byte) (rgb & 0xFF);          // Blue
            }
        }

        // Generate ChaCha20 keystream and XOR to decrypt
        byte[] keystream = generateChaCha20Keystream(key, nonce, encryptedBytes.length);
        byte[] decryptedBytes = new byte[encryptedBytes.length];
        for (int i = 0; i < encryptedBytes.length; i++) {
            decryptedBytes[i] = (byte) (encryptedBytes[i] ^ keystream[i]);
        }

        // Convert decrypted bytes back to image
        BufferedImage decryptedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        index = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = decryptedBytes[index++] & 0xFF;
                int green = decryptedBytes[index++] & 0xFF;
                int blue = decryptedBytes[index++] & 0xFF;
                int rgb = (red << 16) | (green << 8) | blue;
                decryptedImage.setRGB(x, y, rgb);
            }
        }

        // Convert to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(decryptedImage, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Generates ChaCha20 keystream of specified length
     * @param key The 256-bit key (32 bytes)
     * @param nonce The 96-bit nonce (12 bytes)
     * @param length The length of keystream needed
     * @return The keystream bytes
     */
    private byte[] generateChaCha20Keystream(byte[] key, byte[] nonce, int length) {
        try {
            // Create SecretKey from key bytes
            SecretKeySpec secretKey = new SecretKeySpec(key, "ChaCha20");
            
            // Create ChaCha20ParameterSpec with nonce and counter starting at 0
            ChaCha20ParameterSpec parameterSpec = new ChaCha20ParameterSpec(nonce, 0);
            
            // Initialize cipher in encryption mode (we'll use it to generate keystream)
            Cipher cipher = Cipher.getInstance("ChaCha20");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);
            
            // Generate keystream by encrypting zeros
            byte[] zeros = new byte[length];
            return cipher.doFinal(zeros);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate ChaCha20 keystream", e);
        }
    }

    /**
     * Decomposes an image using Discrete Fourier Transform (DFT)
     * @param imageFile The original image file
     * @return ZIP file containing magnitude and phase images for each RGB channel
     * @throws IOException if image processing fails
     */
    public byte[] decomposeWithDFT(MultipartFile imageFile) throws IOException {
        try {
            // Read the original image
            BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
            if (originalImage == null) {
                throw new IOException("Unable to read image file. Supported formats: JPG, PNG, BMP, GIF");
            }

            int width = originalImage.getWidth();
            int height = originalImage.getHeight();
            
            if (width <= 0 || height <= 0) {
                throw new IOException("Invalid image dimensions: " + width + "x" + height);
            }

        // Process each RGB channel separately
        // JTransforms uses 1D arrays, so we store as double[3][height*width*2]
        double[][] dftChannels = new double[3][];
        for (int channel = 0; channel < 3; channel++) {
            // Extract channel data
            double[][] channelData = new double[height][width];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = originalImage.getRGB(x, y);
                    int value = 0;
                    if (channel == 0) value = (rgb >> 16) & 0xFF; // Red
                    else if (channel == 1) value = (rgb >> 8) & 0xFF; // Green
                    else value = rgb & 0xFF; // Blue
                    channelData[y][x] = value;
                }
            }
            
            // Apply 2D FFT using JTransforms
            dftChannels[channel] = apply2DFFT(channelData, width, height);
        }

        // Store magnitude and phase as binary double arrays for full precision
        String[] channelNames = {"red", "green", "blue"};

        // Create ZIP file with binary magnitude and phase data
        ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(zipOutputStream)) {
            // Store dimensions
            ZipEntry dimEntry = new ZipEntry("dimensions.txt");
            zip.putNextEntry(dimEntry);
            zip.write((width + "," + height).getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            
            // Store magnitude and phase as binary double arrays for each channel
            for (int channel = 0; channel < 3; channel++) {
                // Extract magnitude and phase arrays
                double[] magnitudes = new double[width * height];
                double[] phases = new double[width * height];
                
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int idx = (y * width + x) * 2;
                        double real = dftChannels[channel][idx];
                        double imag = dftChannels[channel][idx + 1];
                        int arrayIdx = y * width + x;
                        magnitudes[arrayIdx] = Math.sqrt(real * real + imag * imag);
                        phases[arrayIdx] = Math.atan2(imag, real);
                    }
                }
                
                // Write magnitude array as binary
                ZipEntry magEntry = new ZipEntry(channelNames[channel] + "_magnitude.bin");
                zip.putNextEntry(magEntry);
                ByteBuffer magBuffer = ByteBuffer.allocate(magnitudes.length * 8).order(ByteOrder.LITTLE_ENDIAN);
                for (double mag : magnitudes) {
                    magBuffer.putDouble(mag);
                }
                zip.write(magBuffer.array());
                zip.closeEntry();
                
                // Write phase array as binary
                ZipEntry phaseEntry = new ZipEntry(channelNames[channel] + "_phase.bin");
                zip.putNextEntry(phaseEntry);
                ByteBuffer phaseBuffer = ByteBuffer.allocate(phases.length * 8).order(ByteOrder.LITTLE_ENDIAN);
                for (double phase : phases) {
                    phaseBuffer.putDouble(phase);
                }
                zip.write(phaseBuffer.array());
                zip.closeEntry();
            }
        }

        return zipOutputStream.toByteArray();
        } catch (Exception e) {
            throw new IOException("Error during DFT decomposition: " + e.getMessage(), e);
        }
    }

    /**
     * Reconstructs an image from DFT decomposition
     * @param zipFile The ZIP file containing magnitude and phase images
     * @return The reconstructed image as PNG bytes
     * @throws IOException if image processing fails
     */
    public byte[] reconstructFromDFT(MultipartFile zipFile) throws IOException {
        double[][] magnitudeArrays = new double[3][];
        double[][] phaseArrays = new double[3][];
        int width = 0, height = 0;
        String[] channelNames = {"red", "green", "blue"};

        // Extract binary data from ZIP
        try (ZipInputStream zipInputStream = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                String entryName = entry.getName().toLowerCase();
                
                if (entryName.equals("dimensions.txt")) {
                    ByteArrayOutputStream dimBytes = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zipInputStream.read(buffer)) > 0) {
                        dimBytes.write(buffer, 0, len);
                    }
                    String[] dims = dimBytes.toString(StandardCharsets.UTF_8).split(",");
                    width = Integer.parseInt(dims[0].trim());
                    height = Integer.parseInt(dims[1].trim());
                } else {
                    // Read binary data
                    ByteArrayOutputStream dataBytes = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = zipInputStream.read(buffer)) > 0) {
                        dataBytes.write(buffer, 0, len);
                    }
                    byte[] data = dataBytes.toByteArray();
                    
                    // Parse as double array
                    if (data.length > 0 && data.length % 8 == 0) {
                        double[] doubleArray = new double[data.length / 8];
                        ByteBuffer byteBuffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                        for (int i = 0; i < doubleArray.length; i++) {
                            doubleArray[i] = byteBuffer.getDouble();
                        }
                        
                        // Assign to appropriate array
                        for (int i = 0; i < 3; i++) {
                            if (entryName.contains(channelNames[i])) {
                                if (entryName.contains("magnitude") && entryName.endsWith(".bin")) {
                                    magnitudeArrays[i] = doubleArray;
                                } else if (entryName.contains("phase") && entryName.endsWith(".bin")) {
                                    phaseArrays[i] = doubleArray;
                                }
                            }
                        }
                    }
                }
                zipInputStream.closeEntry();
            }
        }

        // Validate that all data was found
        if (width == 0 || height == 0) {
            throw new IOException("ZIP file must contain dimensions.txt");
        }
        int expectedSize = width * height;
        for (int i = 0; i < 3; i++) {
            if (magnitudeArrays[i] == null || phaseArrays[i] == null) {
                throw new IOException("ZIP file must contain magnitude and phase binary files for all RGB channels");
            }
            if (magnitudeArrays[i].length != expectedSize || phaseArrays[i].length != expectedSize) {
                throw new IOException("Magnitude and phase arrays must have size " + expectedSize + " for channel " + i);
            }
        }

        // Reconstruct complex DFT for each channel
        // JTransforms uses 1D arrays, so we store as double[3][height*width*2]
        double[][] dftChannels = new double[3][];
        for (int channel = 0; channel < 3; channel++) {
            // JTransforms uses 1D packed format: [real0, imag0, real1, imag1, ...] row-wise
            dftChannels[channel] = new double[height * width * 2];

            // Reconstruct complex values from magnitude and phase (full precision)
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int arrayIdx = y * width + x;
                    double magnitude = magnitudeArrays[channel][arrayIdx];
                    double phase = phaseArrays[channel][arrayIdx];

                    // Reconstruct complex number in packed format (row-wise)
                    int idx = (y * width + x) * 2;
                    dftChannels[channel][idx] = magnitude * Math.cos(phase);     // real
                    dftChannels[channel][idx + 1] = magnitude * Math.sin(phase); // imag
                }
            }
        }

        // Apply inverse 2D FFT and reconstruct image
        BufferedImage reconstructed = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int channel = 0; channel < 3; channel++) {
            double[][] channelData = apply2DIFFT(dftChannels[channel], width, height);
            
            // Combine channels into final image
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int value = (int) Math.round(channelData[y][x]);
                    value = Math.min(255, Math.max(0, value));
                    
                    int rgb = reconstructed.getRGB(x, y);
                    int red = (rgb >> 16) & 0xFF;
                    int green = (rgb >> 8) & 0xFF;
                    int blue = rgb & 0xFF;
                    
                    if (channel == 0) red = value;
                    else if (channel == 1) green = value;
                    else blue = value;
                    
                    int newRGB = (red << 16) | (green << 8) | blue;
                    reconstructed.setRGB(x, y, newRGB);
                }
            }
        }

        // Convert to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(reconstructed, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Applies 2D FFT to image data using JTransforms
     * Returns data in 1D packed format: [real0, imag0, real1, imag1, ...] row-wise
     */
    private double[] apply2DFFT(double[][] data, int width, int height) {
        // JTransforms uses 1D array with packed format: real and imaginary parts interleaved
        // For 2D, data is stored row-wise: [row0_col0_real, row0_col0_imag, row0_col1_real, ...]
        double[] packed1D = new double[height * width * 2];
        
        // Pack the real data (imaginary part is 0 for input) - row-wise storage
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int idx = (y * width + x) * 2;
                packed1D[idx] = data[y][x];     // real part
                packed1D[idx + 1] = 0;           // imaginary part (0 for real input)
            }
        }
        
        // Apply 2D FFT (JTransforms expects 1D array)
        DoubleFFT_2D fft2d = new DoubleFFT_2D(height, width);
        fft2d.complexForward(packed1D);
        
        return packed1D;
    }

    /**
     * Applies inverse 2D FFT to complex data in 1D packed format
     */
    private double[][] apply2DIFFT(double[] packedData, int width, int height) {
        // Make a copy to avoid modifying the original
        double[] packed1D = new double[height * width * 2];
        System.arraycopy(packedData, 0, packed1D, 0, height * width * 2);
        
        // Apply inverse 2D FFT (JTransforms expects 1D array)
        DoubleFFT_2D fft2d = new DoubleFFT_2D(height, width);
        fft2d.complexInverse(packed1D, true); // true = scale the result
        
        // Extract real part (unpack) - row-wise storage
        double[][] result = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int idx = (y * width + x) * 2;
                result[y][x] = packed1D[idx]; // real part
            }
        }
        
        return result;
    }

    /**
     * Applies five different filters to an image
     * @param imageFile The original image file
     * @return ZIP file containing 5 filtered images
     * @throws IOException if image processing fails
     */
    public byte[] applyFilters(MultipartFile imageFile) throws IOException {
        // Read the original image
        BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
        if (originalImage == null) {
            throw new IOException("Unable to read image file. Supported formats: JPG, PNG, BMP, GIF");
        }

        // Apply each filter
        BufferedImage blurred = applyBlurFilter(originalImage);
        BufferedImage edgeDetected = applyEdgeDetectionFilter(originalImage);
        BufferedImage sharpened = applySharpFilter(originalImage);
        BufferedImage lowPass = applyLowPassFilter(originalImage);
        BufferedImage highPass = applyHighPassFilter(originalImage);

        // Create ZIP file with all filtered images
        ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(zipOutputStream)) {
            addImageToZip(zip, blurred, "blur_filtered.png");
            addImageToZip(zip, edgeDetected, "edge_detection_filtered.png");
            addImageToZip(zip, sharpened, "sharp_filtered.png");
            addImageToZip(zip, lowPass, "lowpass_filtered.png");
            addImageToZip(zip, highPass, "highpass_filtered.png");
        }

        return zipOutputStream.toByteArray();
    }

    /**
     * Applies blur filter (Gaussian blur)
     */
    private BufferedImage applyBlurFilter(BufferedImage image) {
        // Gaussian blur kernel (5x5)
        double[][] kernel = {
            {1.0/273, 4.0/273, 7.0/273, 4.0/273, 1.0/273},
            {4.0/273, 16.0/273, 26.0/273, 16.0/273, 4.0/273},
            {7.0/273, 26.0/273, 41.0/273, 26.0/273, 7.0/273},
            {4.0/273, 16.0/273, 26.0/273, 16.0/273, 4.0/273},
            {1.0/273, 4.0/273, 7.0/273, 4.0/273, 1.0/273}
        };
        return applyConvolution(image, kernel);
    }

    /**
     * Applies edge detection filter (Sobel operator)
     */
    private BufferedImage applyEdgeDetectionFilter(BufferedImage image) {
        // Convert to grayscale first
        BufferedImage grayImage = convertToGrayscale(image);
        
        // Sobel X kernel
        double[][] sobelX = {
            {-1, 0, 1},
            {-2, 0, 2},
            {-1, 0, 1}
        };
        
        // Sobel Y kernel
        double[][] sobelY = {
            {-1, -2, -1},
            {0, 0, 0},
            {1, 2, 1}
        };
        
        BufferedImage gx = applyConvolution(grayImage, sobelX);
        BufferedImage gy = applyConvolution(grayImage, sobelY);
        
        // Combine Gx and Gy: sqrt(Gx^2 + Gy^2)
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgbX = gx.getRGB(x, y);
                int rgbY = gy.getRGB(x, y);
                int gxVal = (rgbX >> 16) & 0xFF;
                int gyVal = (rgbY >> 16) & 0xFF;
                
                int magnitude = (int) Math.sqrt(gxVal * gxVal + gyVal * gyVal);
                magnitude = Math.min(255, Math.max(0, magnitude));
                
                int rgb = (magnitude << 16) | (magnitude << 8) | magnitude;
                result.setRGB(x, y, rgb);
            }
        }
        
        return result;
    }

    /**
     * Applies sharpening filter (unsharp mask)
     */
    private BufferedImage applySharpFilter(BufferedImage image) {
        // Sharpening kernel
        double[][] kernel = {
            {0, -1, 0},
            {-1, 5, -1},
            {0, -1, 0}
        };
        return applyConvolution(image, kernel);
    }

    /**
     * Applies low-pass filter (box blur - removes high frequencies)
     */
    private BufferedImage applyLowPassFilter(BufferedImage image) {
        // Box blur kernel (3x3)
        double[][] kernel = {
            {1.0/9, 1.0/9, 1.0/9},
            {1.0/9, 1.0/9, 1.0/9},
            {1.0/9, 1.0/9, 1.0/9}
        };
        return applyConvolution(image, kernel);
    }

    /**
     * Applies high-pass filter (edge enhancement - removes low frequencies)
     */
    private BufferedImage applyHighPassFilter(BufferedImage image) {
        // High-pass kernel
        double[][] kernel = {
            {-1, -1, -1},
            {-1, 9, -1},
            {-1, -1, -1}
        };
        return applyConvolution(image, kernel);
    }

    /**
     * Applies convolution operation to an image
     */
    private BufferedImage applyConvolution(BufferedImage image, double[][] kernel) {
        int width = image.getWidth();
        int height = image.getHeight();
        int kernelSize = kernel.length;
        int kernelRadius = kernelSize / 2;
        
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double sumR = 0, sumG = 0, sumB = 0;
                
                for (int ky = 0; ky < kernelSize; ky++) {
                    for (int kx = 0; kx < kernelSize; kx++) {
                        int px = x + kx - kernelRadius;
                        int py = y + ky - kernelRadius;
                        
                        // Handle edge cases with mirroring
                        if (px < 0) px = 0;
                        if (px >= width) px = width - 1;
                        if (py < 0) py = 0;
                        if (py >= height) py = height - 1;
                        
                        int rgb = image.getRGB(px, py);
                        int r = (rgb >> 16) & 0xFF;
                        int g = (rgb >> 8) & 0xFF;
                        int b = rgb & 0xFF;
                        
                        double weight = kernel[ky][kx];
                        sumR += r * weight;
                        sumG += g * weight;
                        sumB += b * weight;
                    }
                }
                
                // Clamp values to 0-255
                int r = (int) Math.round(sumR);
                int g = (int) Math.round(sumG);
                int b = (int) Math.round(sumB);
                r = Math.min(255, Math.max(0, r));
                g = Math.min(255, Math.max(0, g));
                b = Math.min(255, Math.max(0, b));
                
                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        
        return result;
    }

    /**
     * Converts image to grayscale
     */
    private BufferedImage convertToGrayscale(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage gray = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // Luminance formula
                int grayValue = (int) (0.299 * r + 0.587 * g + 0.114 * b);
                int grayRGB = (grayValue << 16) | (grayValue << 8) | grayValue;
                gray.setRGB(x, y, grayRGB);
            }
        }
        
        return gray;
    }

    /**
     * Helper method to add an image to a ZIP file
     */
    private void addImageToZip(ZipOutputStream zip, BufferedImage image, String filename) throws IOException {
        ZipEntry entry = new ZipEntry(filename);
        zip.putNextEntry(entry);
        
        ByteArrayOutputStream imageBytes = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", imageBytes);
        zip.write(imageBytes.toByteArray());
        
        zip.closeEntry();
    }
}

